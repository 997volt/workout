package com.example.androidapp.ui.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.PlanStallFinder
import com.example.androidapp.domain.PlanVolumeFinder
import com.example.androidapp.domain.RestTimer
import com.example.androidapp.domain.TimeSource
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.dataResultOf
import com.example.androidapp.domain.getOrNull
import com.example.androidapp.domain.model.Activity
import com.example.androidapp.domain.model.CalibrationTarget
import com.example.androidapp.domain.model.JOINT_PAIN_SEVERE_LEVEL
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.PendingProgression
import com.example.androidapp.domain.model.PerformedExercise
import com.example.androidapp.domain.model.PerformedSetSpec
import com.example.androidapp.domain.model.PersonalRecordMoment
import com.example.androidapp.domain.model.PersonalRecords
import com.example.androidapp.domain.model.PlanStall
import com.example.androidapp.domain.model.PreviousPerformance
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.ProgressionPrompt
import com.example.androidapp.domain.model.RecoveryVerdict
import com.example.androidapp.domain.model.STALL_SESSIONS
import com.example.androidapp.domain.model.SessionExercise
import com.example.androidapp.domain.model.SetEntry
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSession
import com.example.androidapp.domain.model.VolumeSuggestion
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.domain.model.isAtLeast
import com.example.androidapp.domain.model.pendingProgressionFor
import com.example.androidapp.domain.model.recoveryVerdict
import com.example.androidapp.domain.model.runContinuesAfter
import com.example.androidapp.domain.model.sorenessSpeaksFor
import com.example.androidapp.domain.repository.DeloadRepository
import com.example.androidapp.domain.repository.MeasurementRepository
import com.example.androidapp.domain.repository.ProgramRepository
import com.example.androidapp.domain.repository.ProgressionRepository
import com.example.androidapp.domain.repository.SettingsRepository
import com.example.androidapp.domain.repository.TemplateRepository
import com.example.androidapp.domain.repository.WorkoutRepository
import com.example.androidapp.ui.components.SetEdit
import com.example.androidapp.ui.components.WriteOutcome
import com.example.androidapp.ui.navigation.ActiveWorkout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Duration
import java.time.ZoneId
import javax.inject.Inject

/**
 * One marked plan's "use today's weights" line at the finish (ROADMAP N309).
 *
 * The targets are the plan's own work sets by place, carrying only the performed weight and assistance:
 * reps, range, hold and target effort stay the plan's, and a place with no counterpart is not invented.
 */
data class CalibrationNotice(
    val templateExerciseId: String,
    val exerciseName: String,
    val setCount: Int,
    val topWeightGrams: Long,
    val topAssistanceGrams: Long,
    val weightUnit: WeightUnit,
    val targets: List<CalibrationTarget>,
)

/**
 * One lift whose joint pain is severe enough to ask the finish for a decision (ROADMAP N377).
 *
 * The gate stopped the step and the offer; at 7 or more the pain is also the deload/replace question's, and
 * the card names the joint and the lifter's level as its reason. The answer is the existing plan edit, so this
 * carries only what the hand-off needs.
 */
data class RecoveryNotice(
    val exerciseName: String,
    val templateId: String,
    val templateExerciseId: String,
    val exerciseId: String,
    val pain: JointPain,
)

/** The marked plans a finish owes a question, and the read's failure when it could not answer (B452). */
private data class CalibrationRead(
    val notices: List<CalibrationNotice>,
    val error: DataError?,
)

/**
 * Where the finish's stall decision goes (ROADMAP N310): the plan screen, with the target it must open.
 *
 * [replace] false opens the deload confirm, true the replace sheet; both are the plan editor's, so the undo
 * lives there (decision 3a). The workout screen navigates and is popped; it never writes the plan itself.
 */
data class PlanHandOff(
    val programId: String,
    val templateId: String,
    val templateExerciseId: String,
    val replace: Boolean,
    /**
     * True when the workout stays behind the plan editor so the next notice can be asked (N377).
     *
     * The recovery card can owe several lifts, and its hand-off is one lift at a time. A stall hand-off
     * still replaces the workout (N310, decision 3a); a recovery hand-off is pushed so the next card is
     * waiting when the editor returns.
     */
    val returnsForNext: Boolean = false,
)

/**
 * Where the auto-progression note's *Edit* goes (ROADMAP N396): the session's plan, at the lift it changed.
 *
 * [exerciseId] is the plan entry the note's moment names, so the editor can open that block rather than
 * make a long plan's lift a scroll away. The template is the session's own, which is the plan the batch
 * wrote to; the editor owns the targets and the write boundary from there.
 */
data class AutoEditTarget(
    val templateId: String,
    val exerciseId: String? = null,
    /**
     * The planned set the batch moved, or null when the note moved none (ROADMAP N405).
     *
     * The editor opens this set's own dialog on entry, so *Edit* lands on the *Reps from* / *Reps to* the
     * note changed rather than on the block that holds them.
     */
    val setId: String? = null,
)

/**
 * Owns the active workout: its exercises, their sets, and the rest timer
 * (ROADMAP P1.2, P1.3, P1.4, P1.8).
 *
 * The screen auto-starts a session on entry. That is deliberate: the whole point
 * of P1.8 is that the session exists in the database before anything is logged,
 * so a process death or a crash mid-set leaves a recoverable workout rather than
 * nothing. A session with no exercises is left for the user to discard rather
 * than cleaned up implicitly — an invisible delete is worse than a visible one.
 */
// The logger owns the session, its sets, its rest, its edits and its prompt: splitting it by function would put
// one write's read in a different object from the write it guards, which is the locking B126/B129 exists to stop.
// Each constructor parameter is a different port it has to ask (N219 added the body's weight on record). The two
// ceilings this type crosses are recorded in detekt.yml, where a reviewer sees them (B255).
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val timeSource: TimeSource,
    private val templateRepository: TemplateRepository,
    private val programRepository: ProgramRepository,
    private val stallFinder: PlanStallFinder,
    private val planVolumeFinder: PlanVolumeFinder,
    private val progressionRepository: ProgressionRepository,
    savedStateHandle: SavedStateHandle,
    private val settingsRepository: SettingsRepository,
    private val measurementRepository: MeasurementRepository,
    private val deloadRepository: DeloadRepository,
) : ViewModel() {

    /**
     * Set when the workout was started from a template (ROADMAP N3).
     *
     * It only ever matters for the call that *opens* the session; the repository
     * seeds the exercises there, inside the same transaction. A resumed session
     * leaves this unused, which is what makes a template start idempotent.
     */
    private val templateId: String? = savedStateHandle.toRoute<ActiveWorkout>().templateId

    /**
     * The finished workout whose exercises this session opens with, or null (ROADMAP N29, N48).
     *
     * A start argument like the template: it is consumed once, when the session is opened, and a
     * resumed session ignores it.
     */
    private val repeatSessionId: String? = savedStateHandle.toRoute<ActiveWorkout>().repeatSessionId

    /**
     * The program slot this workout was started from, or null (ROADMAP P3.8).
     *
     * A start argument rather than a stored fact: the session still records only the template
     * (P3.3). Since N73 it matters once — the offer the lifter sees is made from *that slot's*
     * history rather than the exercise's — because the plan itself is the template's.
     */
    private val slotId: String? = savedStateHandle.toRoute<ActiveWorkout>().slotId

    /**
     * True when this workout was started from a program's slot (ROADMAP N41).
     *
     * The discard prompt says so, because only a finished session settles a scheduled occurrence
     * (P3.5): dropping out of a scheduled slot is recorded as a miss rather than as no workout at
     * all. A session started from an unscheduled template is not a program occurrence, so it gets
     * no such warning.
     */
    val startedFromProgram: Boolean get() = slotId != null

    private val lastError = MutableStateFlow<DataError?>(null)

    /**
     * Orders every write to a set against every other (ROADMAP N23, B118, B126, B129).
     *
     * Logging a set reads what this session has already done, compares the set against it, and only then
     * writes. Each of those is a suspension point, so two taps close together used to interleave: both
     * reads ran before either write landed, both compared against **history alone**, and the lighter set
     * was announced as a record over the heavier one beside it. B118 moved that read to the repository,
     * which closed the gap between a write committing and the screen's state catching up; this closes the
     * gap between two writes.
     *
     * **B129 widened it from logging to every set write.** The comparison is made of two reads —
     * history, then this session's sets for the movement — and an edit or a delete landing between them
     * moves the picture the log compared against: the comparison sees a row the write beside it is
     * removing, or misses one it is lowering, and the banner is announced over a set that is no longer
     * what it was. Neither of those announces anything, so that is the whole of the defect — a comparison
     * briefly stale rather than a false banner, which is what makes it lower severity than B126 and not
     * the same one. Ordering the writes is the answer rather than snapshotting the comparison: the log's
     * reads and its write stay one step, so what it compared is what it wrote against.
     *
     * **B134 brought the undo in too.** `onUndoDelete` writes a set — it calls `logSet` to put back the
     * row a soft delete hid — and the snackbar offering it is on screen while a log can be in flight, so
     * leaving it out let the restored set land between the comparison's two reads and be missed, or
     * announced as beaten when it is already back. The first cut argued it could not interleave because
     * it runs to its first suspension on the main dispatcher, but `logSet`'s first suspension **is** the
     * write; the lock is what actually orders it.
     *
     * `onAddExercise` stays outside, and that is not the same omission: it adds an exercise row rather
     * than a set, so it moves nothing a comparison reads.
     */
    private val writingASet = Mutex()

    /**
     * The app-wide default rest, kept current while the screen is open (ROADMAP N21).
     *
     * Collected rather than read once: a change made in settings must reach a workout that is
     * already running, which is the reason the store exposes a `Flow` at all. Public since N44:
     * with the countdown off the screen shows what an exercise prescribes, falling back to this.
     */
    val defaultRestSeconds = settingsRepository.observeDefaultRestSeconds()
        .stateIn(viewModelScope, SharingStarted.Eagerly, RestTimer.DEFAULT_SECONDS)

    /**
     * Whether the rest between sets is counted down at all (ROADMAP N44).
     *
     * Read from settings rather than held as its own state: turning it off must stop a rest that is
     * already running, not only the next one.
     */
    val restTimerEnabled: StateFlow<Boolean> = settingsRepository.observeRestTimerEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /**
     * What *Done* does with the next step a plan earned (ROADMAP N66, P3.17).
     *
     * Read from settings rather than held as its own state: the answer is the app's, and this reads it
     * at the moment Done is tapped (N74 moved that decision here from the screen). *Ask* by default, so
     * an upgrade changes nothing.
     */
    private val progressionMode: StateFlow<ProgressionMode> =
        settingsRepository.observeProgressionMode()
            .stateIn(viewModelScope, SharingStarted.Eagerly, ProgressionMode.SUGGEST)

    /**
     * Whether a finished rest is heard as well as seen (ROADMAP N27).
     *
     * Read from settings rather than held as its own state: the flag belongs to the app, and the
     * screen only needs the current answer.
     */
    val restCueEnabled: StateFlow<Boolean> = settingsRepository.observeRestCueEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /** Whether the screen should stay awake while this workout is open (ROADMAP N27). */
    val keepScreenOn: StateFlow<Boolean> = settingsRepository.observeKeepScreenOn()
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /**
     * The record just set, if the last logged set was one (ROADMAP N23).
     *
     * Not dismissible on purpose: it clears when the next set is logged, which is when the
     * news is stale — a banner that needs dismissing is a banner in the way between sets.
     */
    private val _personalRecord = MutableStateFlow<PersonalRecordMoment?>(null)
    val personalRecord: StateFlow<PersonalRecordMoment?> = _personalRecord.asStateFlow()

    /**
     * A set that cannot be written until the lifter's weight is known (ROADMAP N219).
     *
     * A state rather than a silent default: a bodyweight set whose load is unknown is not a set of zero
     * kilograms, and writing one would put a figure in every volume and 1RM trend that never happened.
     */
    private val _bodyweightPrompt = MutableStateFlow<PendingBodyweight?>(null)
    val bodyweightPrompt: StateFlow<PendingBodyweight?> = _bodyweightPrompt.asStateFlow()

    /**
     * The stalled lifts of a workout that has just finished (ROADMAP N305).
     *
     * Not a review: what a session did is read back in history, and the only fact the finish still states
     * is the one a lifter cannot see from the screen — a lift that has stopped moving. Null when there is
     * nothing to say.
     */
    private val _stallNotice = MutableStateFlow<List<PlanStall>?>(null)
    val stallNotice: StateFlow<List<PlanStall>?> = _stallNotice.asStateFlow()

    /** The find-the-weight prompt waiting at the finish, before the stall notice (ROADMAP N309). */
    private val _calibrationNotice = MutableStateFlow<List<CalibrationNotice>?>(null)
    val calibrationNotice: StateFlow<List<CalibrationNotice>?> = _calibrationNotice.asStateFlow()

    /** The marked plan whose answer last failed to write, so the dialog can offer a way out (B422). */
    private val _calibrationError = MutableStateFlow<CalibrationNotice?>(null)

    /** A finish that could not read the marked plans, held for one acknowledgement (B452). */
    private val _calibrationReadError = MutableStateFlow<DataError?>(null)
    val calibrationReadError: StateFlow<DataError?> = _calibrationReadError.asStateFlow()
    val calibrationError: StateFlow<CalibrationNotice?> = _calibrationError.asStateFlow()

    /** The plan's earned set, offered at *Done* (N311). */
    private val _volumeSuggestion = MutableStateFlow<VolumeSuggestion?>(null)
    val volumeSuggestion: StateFlow<VolumeSuggestion?> = _volumeSuggestion.asStateFlow()

    /** The set an accepted suggestion appended, for the snackbar's undo (N311). */
    private val _volumeUndo = MutableStateFlow<String?>(null)
    val volumeUndo: StateFlow<String?> = _volumeUndo.asStateFlow()

    /** One Add/Undo in flight at a time (B438): a second press would append twice or remove twice. */
    private var volumeAddInFlight = false
    private var volumeUndoInFlight = false

    /** The program the finish's stalls belong to, for the hand-off (N310). */
    private val _stallProgramId = MutableStateFlow<String?>(null)

    /** The plan hand-off the route navigates to (N310). */
    private val _planHandOff = MutableStateFlow<PlanHandOff?>(null)
    val planHandOff: StateFlow<PlanHandOff?> = _planHandOff.asStateFlow()

    /**
     * The finish's decisions, owed once the calibration prompt has been answered (N305, N309, N377).
     *
     * One batch rather than one pending field per card: the order is fixed — calibration, then the joint-pain
     * card, then the stall card — and the batch is what lets each step hand the rest to the next.
     */
    private val pendingDecisions = MutableStateFlow<FinishDecisions?>(null)

    /** The joint-pain card the finish is showing, or null (ROADMAP N377). */
    private val _recoveryNotice = MutableStateFlow<List<RecoveryNotice>?>(null)
    val recoveryNotice: StateFlow<List<RecoveryNotice>?> = _recoveryNotice.asStateFlow()

    /** The joint-pain notices still owed after the one on screen, worst first (N377). */
    private var pendingRecoveries: List<RecoveryNotice> = emptyList()

    /** The stalls still owed after the joint-pain card, or null (N305, N310). */
    private val pendingStallNotice = MutableStateFlow<FinishStalls?>(null)

    private data class FinishStalls(val programId: String, val stalls: List<PlanStall>)

    /** Everything the finish owes, in the order the screen states it (N377, N310). */
    private data class FinishDecisions(
        val programId: String,
        val stalls: List<PlanStall>,
        val recoveries: List<RecoveryNotice>,
    )

    private val pendingUndo = MutableStateFlow<SetEntry?>(null)
    private val previousByExercise = MutableStateFlow<Map<String, PreviousPerformance>>(emptyMap())

    /** The exercise just marked done, awaiting the snackbar's undo (ROADMAP N7). */
    private val pendingFinishedExercise = MutableStateFlow<String?>(null)

    /**
     * The progression question a *Done* froze, or null while none is open (ROADMAP N74).
     *
     * Held rather than derived, and it has to be: the offer is computed from the plan's target and the
     * session's work, so the first step written would re-arm the same set's offer on the next read.
     * Holding it is also what lets a pick survive a rotation mid-answer, since a local `remember`
     * would not.
     */
    private val _pendingProgression = MutableStateFlow<PendingProgression?>(null)
    val pendingProgression: StateFlow<PendingProgression?> = _pendingProgression.asStateFlow()

    /**
     * The moment auto progression just produced, or null while there is nothing to read back (N299, N392).
     *
     * One moment is on screen at a time; the rest wait in [queuedAutoSteps] until the note is read or
     * edited, because the note is the read-back of the batch and a queue is what keeps an earlier batch
     * from being replaced unseen (B402). Held until dismissed or edited — never replaced by the next
     * exercise's steps. A snackbar would queue behind the finish snackbar the same *Done* produces; the
     * exercise's own row is the one place the news and its edit entry can both be seen (N389, N396).
     */
    private val _autoStep = MutableStateFlow<AutoProgressionMoment?>(null)
    val autoStep: StateFlow<AutoProgressionMoment?> = _autoStep.asStateFlow()

    /**
     * The plan the note's *Edit* asked to open, or null (ROADMAP N396).
     *
     * A navigation request rather than a plan write: the template editor owns the targets, its validation
     * and its own undo, so the workout only names what to open and where.
     */
    private val _autoEdit = MutableStateFlow<AutoEditTarget?>(null)
    val autoEdit: StateFlow<AutoEditTarget?> = _autoEdit.asStateFlow()

    /**
     * The exercise a *Done* held instead of writing, or null (ROADMAP N377).
     *
     * A step that is not written is not a step the app took, so there is no undo — but there is a reason, and
     * the same silence that would read as a bug on the write path reads as a bug here. The banner stays until
     * dismissed, like the auto one, so a lifter who looked away can still see why the plan stayed put.
     */
    private val _recoveryHold = MutableStateFlow<RecoveryHoldMoment?>(null)
    val recoveryHold: StateFlow<RecoveryHoldMoment?> = _recoveryHold.asStateFlow()

    /** Moments waiting behind the one on screen, oldest first (B402). Main-thread only. */
    private val queuedAutoSteps = ArrayDeque<AutoProgressionMoment>()

    /** Exercises with a finish in flight; a second *Done* waits for it (B474, B491). */
    private val finishing = mutableSetOf<String>()

    /** Emits true once a finish or discard succeeds, so the screen can leave. */
    private val _closed = MutableStateFlow(false)
    val closed: StateFlow<Boolean> = _closed

    /** The last set edit's answer, so its editor closes on success and stays on a refusal (B284). */
    private val setWrite = MutableStateFlow<SetWrite?>(null)
    val setWriteOutcome: StateFlow<SetWrite?> = setWrite.asStateFlow()

    /**
     * The token of the latest successful activity-number write, so each save answers its own tap (N413).
     *
     * Zero means there is no confirmation waiting; every success raises it, and the screen acknowledges the
     * token it showed. A second save while the first notice is on screen therefore still raises a new token.
     */
    private val _activityMetricsSavedToken = MutableStateFlow(0)
    val activityMetricsSavedToken: StateFlow<Int> = _activityMetricsSavedToken.asStateFlow()

    /**
     * Shared so the session is not queried once per downstream flow.
     */
    private val activeSession = workoutRepository.observeActiveSession()
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), replay = 1)

    /**
     * The plan the open session follows (ROADMAP N14, B117).
     *
     * Read from the **session**, which records the template it was started from (`startOrResumeSession`),
     * rather than from the route alone: the route's argument says how the workout was *asked to begin* and
     * is absent on a resume, which is why resuming from home used to drop the plan. It still answers while
     * the session is being created, before there is a row to read.
     *
     * Nothing is snapshotted: editing the template changes what the plan says, which is what N16 calls a
     * living template.
     */
    private val plannedExercises: Flow<List<TemplateExercise>> =
        activeSession
            .map { it?.templateId ?: templateId }
            .distinctUntilChanged()
            .flatMapLatest { id ->
                if (id == null) flowOf(emptyList()) else templateRepository.observeExercises(id)
            }

    private val sessionExercises: Flow<List<SessionExercise>> = activeSession
        .flatMapLatest { session ->
            if (session == null) flowOf(emptyList()) else workoutRepository.observeSessionExercises(session.id)
        }

    /**
     * Shared as state so the ViewModel can look a set up synchronously. That is
     * what lets delete/undo be expressed by id, instead of handing the screen a
     * domain object it has no other use for.
     */
    private val setsState: StateFlow<List<SetEntry>> = activeSession
        .flatMapLatest { session ->
            if (session == null) flowOf(emptyList()) else workoutRepository.observeSets(session.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    /** The three session-shaped sources, kept together so the combine below stays three deep. */
    private data class SessionPart(
        val session: WorkoutSession?,
        val exercises: List<SessionExercise>,
        val sets: List<SetEntry>,
    )

    /** What the plan says and what history answers (ROADMAP N73: the plan is the template's). */
    private data class PlanPart(
        val planned: List<TemplateExercise>,
        val previous: Map<String, PreviousPerformance>,
        /** The app-wide unit, so a change to it re-resolves every row's own (ROADMAP N64). */
        val unit: WeightUnit,
    )

    /**
     * Whether the open workout is a day of a live deload week (ROADMAP B400).
     *
     * Read through the session's template, the same key auto progression resolves, so a start from home,
     * the template list or a repeat all answer, and a resume survives. False until the session exists: there
     * is no plan to stop earning a step before then.
     */
    private val isDeloadWorkout: Flow<Boolean> = activeSession
        .map { it?.templateId ?: templateId }
        .distinctUntilChanged()
        .flatMapLatest { id ->
            if (id == null) flowOf(false) else deloadRepository.observeDeloadWorkout(id)
        }

    private val snapshots: Flow<Snapshot> = combine(
        combine(activeSession, sessionExercises, setsState) { session, exercises, logged ->
            SessionPart(session, exercises, logged)
        },
        combine(previousByExercise, plannedExercises, settingsRepository.observeWeightUnit()) {
                previous,
                planned,
                unit,
            ->
            PlanPart(planned, previous, unit)
        },
        isDeloadWorkout,
    ) { session, plan, deload ->
        Snapshot(
            session = session.session,
            exercises = session.exercises,
            sets = session.sets,
            previous = plan.previous,
            planned = plan.planned,
            unit = plan.unit,
            isDeloadWorkout = deload,
        )
    }

    /** Drives both the elapsed clock and the rest countdown; stops when unsubscribed. */
    private val ticker: Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(TICK_MILLIS)
        }
    }

    val uiState: StateFlow<ActiveWorkoutUiState> = combine(
        snapshots,
        lastError,
        pendingUndo,
        pendingFinishedExercise,
    ) { snapshot, error, undo, finished ->
        snapshot.toUiState(
            error = error,
            undo = undo,
            pendingFinishedExerciseId = finished,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ActiveWorkoutUiState(),
    )

    /**
     * Ticks once a second.
     *
     * Nothing in the state above depends on it, so a tick can only recompose the
     * two composables that read this — the elapsed header and the rest bar.
     */
    val clock: StateFlow<WorkoutClock> = combine(activeSession, ticker) { session, _ ->
        val now = timeSource.now()
        WorkoutClock(
            elapsed = session
                ?.let { WorkoutFormat.elapsed(Duration.between(it.startedAt, now)) }
                .orEmpty(),
            restSecondsRemaining = RestTimer.remainingSeconds(session?.restEndsAt, now),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = WorkoutClock(),
    )

    /** The history read this session opens with (ROADMAP N73, P3.8), kept in its own file (N285). */
    private val previousPerformanceSeeder = PreviousPerformanceSeeder(
        sessionExercises = sessionExercises,
        activeSession = activeSession,
        previousByExercise = previousByExercise,
        slotId = slotId,
        programRepository = programRepository,
        workoutRepository = workoutRepository,
    )

    init {
        viewModelScope.launch {
            // Repeating is the same open, with one finished workout's exercises as the seed instead
            // of a plan's — both go through the one append path (ROADMAP N3, N29, N48). The template
            // is the whole plan, so nothing else travels with it (N73).
            val opened =
                if (repeatSessionId != null) {
                    workoutRepository.repeatSession(repeatSessionId)
                } else {
                    workoutRepository.startOrResumeSession(templateId)
                }
            when (val result = opened) {
                // **Nothing asks for the readiness note** (N140): a new session no longer opens into the
                // dialog, and the row in the header is the only way in. Opening is not the moment to write
                // it — the lifter has not done anything yet — and the prompt was doing the work the row
                // should: being findable.
                is DataResult.Success -> lastError.value = null

                is DataResult.Failure -> lastError.value = result.error
            }
        }

        // "Off" means the timer is genuinely not running (N44): a rest already counted down is
        // cleared when the switch goes off, rather than left ticking behind a static label.
        viewModelScope.launch {
            restTimerEnabled.collect { enabled ->
                if (!enabled) workoutRepository.clearRest()
            }
        }

        // Load each exercise's previous performance once, when it first appears. The read itself lives in
        // PreviousPerformanceSeeder.kt with the rest of the history lookup (ROADMAP N285).
        viewModelScope.launch {
            previousPerformanceSeeder.seed { lastError.value = it }
        }
    }

    fun onAddExercise(exerciseId: String) = write { sessionId ->
        workoutRepository.addExercise(sessionId, exerciseId)
    }

    fun onRemoveExercise(sessionExerciseId: String) = write {
        val removed = workoutRepository.removeExercise(sessionExerciseId)
        if (removed is DataResult.Success) forgetAutoStepFor(sessionExerciseId)
        removed
    }

    /**
     * Moves one exercise one place in the session's own order (ROADMAP N54).
     *
     * Order matters mid-session — a rack taken, equipment moved — and the only way to change it used
     * to be editing the template, which rewrote every future run for a reason that belonged to one
     * afternoon. [delta] is -1 for up and +1 for down, the template editor's own gesture; the template
     * is never written, which is N16's "a session reads it at the start" applied to order.
     */
    fun onMoveExercise(sessionExerciseId: String, delta: Int) = write {
        workoutRepository.moveExercise(sessionExerciseId, delta)
    }

    /**
     * Closes an exercise (ROADMAP N7, N50, N74).
     *
     * With no question open this is the *Done* button, and where a plan can answer it that **opens
     * the question instead of closing the exercise** (N50, N74). The question is frozen here rather
     * than read back later: the offer is computed from the plan's target and the session's work, so
     * writing one step would re-arm the same set's offer on the next read. The setting can withdraw
     * the question entirely (N66), and an exercise with no plan never has one to ask.
     *
     * With a question already open for this exercise it is *Not now*: declining is a finish, not a
     * nudge, so the question is dropped and nothing is written (N50). Committing is
     * [onConfirmProgression] because it has work to do before the finish.
     *
     * The ratings used to ride in here (N8): *Done* opened *How did that feel?* and the answer was
     * written on the way to finishing, so it is written by [onRateExercise] instead — with nothing
     * written if the lifter never rated it.
     */
    fun onFinishExercise(sessionExerciseId: String) {
        val questionOpen = _pendingProgression.value?.sessionExerciseId == sessionExerciseId
        val row = uiState.value.exercises.firstOrNull { it.id == sessionExerciseId }
        // **The movement's own answer is the most specific** (ROADMAP N235): only a movement with no
        // answer can fall through to the program's switch and then to the app setting.
        val movementMode = row?.progressionMode
        // **A deload workout earns no step** (ROADMAP B400): the lighter week is the point, so *Done*
        // finishes it with no question and no write, whatever the movement or device mode says.
        val isDeload = uiState.value.isDeloadWorkout && row?.progression?.hasPlan == true
        when {
            questionOpen -> {
                // *Not now* finishes the exercise, and **records what was offered** (ROADMAP N236): the
                // offer was frozen from the plan as it stood, so nothing can recompute it once the plan
                // moves on. The guard is taken before the question is cleared, so a tap after this one
                // cannot take the auto branch while the decline and finish are still writing (B491).
                if (!finishing.add(sessionExerciseId)) return
                val pending = _pendingProgression.value
                val declined = pending?.sets
                    .orEmpty()
                    .flatMap { it.prompt.offer?.directions.orEmpty() }
                    .toSet()
                // The volume rule judges the same prompt the question did, before any accepted step moves
                // the plan (B437).
                val prompt = pending?.let { question ->
                    ProgressionPrompt(sets = question.sets.map { it.prompt })
                }
                _pendingProgression.value = null
                viewModelScope.launch {
                    try {
                        // A failed record does not stop the finish: the lifter declined, and the exercise
                        // is done either way. The failure is stated **after** the finish, because
                        // finishing clears the error channel on success — saying it before is saying it
                        // to nobody (B309).
                        val declineError = if (declined.isNotEmpty()) {
                            (workoutRepository.declineProgression(sessionExerciseId, declined) as? DataResult.Failure)
                                ?.error
                        } else {
                            null
                        }
                        finishExercise(sessionExerciseId, prompt)
                        if (declineError != null && lastError.value == null) lastError.value = declineError
                    } finally {
                        finishing.remove(sessionExerciseId)
                    }
                }
            }

            isDeload -> launchFinish(sessionExerciseId) {
                finishExercise(sessionExerciseId, row.progression)
            }

            movementMode != null -> finishWithMode(sessionExerciseId, row, movementMode)
            row?.progression?.hasPlan != true -> launchFinish(sessionExerciseId) {
                finishExercise(sessionExerciseId, row?.progression)
            }

            else -> launchFinish(sessionExerciseId) {
                resolveAutoAndFinish(sessionExerciseId, row)
            }
        }
    }

    /**
     * Resolves whether this session is inside a program that adjusts itself (ROADMAP N299).
     *
     * The read is through the session's **template**, because a session records only that: it is
     * what makes a start from home, the template list or a repeat all count, and what survives a
     * resume. A failed read is said and then falls back to the device's own answer, so a storage
     * error cannot silently turn a mode off.
     */
    private suspend fun resolveAutoAndFinish(
        sessionExerciseId: String,
        row: SessionExerciseRow,
    ) {
        val templateId = uiState.value.sessionTemplateId
        val autoProgram = if (templateId == null) {
            null
        } else {
            when (val read = progressionRepository.autoProgramForTemplate(templateId)) {
                is DataResult.Success -> read.data
                is DataResult.Failure -> {
                    lastError.value = read.error
                    null
                }
            }
        }
        if (autoProgram != null) {
            applyAutoProgression(sessionExerciseId, row)
        } else {
            // The auto branch already holds the finish guard, so this fallback finish must not take it
            // again (B491).
            finishWithMode(sessionExerciseId, row, progressionMode.value, alreadyGuarded = true)
        }
    }

    /**
     * Runs one finish for an exercise, or drops the tap if one is already writing (B474, B491).
     *
     * Every branch that starts a finish goes through this, not only the auto one: a second *Done* after
     * *Not now* would otherwise see no question and take the auto branch while the decline and finish
     * were still in flight, and write a step the lifter had just refused.
     */
    private fun launchFinish(sessionExerciseId: String, block: suspend () -> Unit) {
        if (!finishing.add(sessionExerciseId)) return
        viewModelScope.launch {
            try {
                block()
            } finally {
                finishing.remove(sessionExerciseId)
            }
        }
    }

    /** The question or the finish a non-auto exercise gets (N50, N66, N235). */
    private fun finishWithMode(
        sessionExerciseId: String,
        row: SessionExerciseRow?,
        mode: ProgressionMode,
        alreadyGuarded: Boolean = false,
    ) {
        if (mode != ProgressionMode.OFF && row?.progression?.hasPlan == true) {
            val question = pendingProgressionFor(
                sessionExerciseId = sessionExerciseId,
                exerciseName = row.name,
                unit = row.weightUnit,
                prompt = row.progression,
            )
            // *Apply at Done* starts with every earned step picked, so one press writes them all; the
            // lifter still reads the answer, and nothing is written until it (N33, P3.17).
            _pendingProgression.value = if (mode == ProgressionMode.APPLY_AT_DONE) {
                question.chooseEveryOffer()
            } else {
                question
            }
        } else if (alreadyGuarded) {
            // The caller's guard covers this launch; taking it again would deadlock the finish.
            viewModelScope.launch { finishExercise(sessionExerciseId, row?.progression) }
        } else {
            launchFinish(sessionExerciseId) { finishExercise(sessionExerciseId, row?.progression) }
        }
    }

    /**
     * Writes every earned step without asking, then finishes the exercise (ROADMAP N299).
     *
     * The order is the plan's: the write, its record, then the finish. A failure leaves the exercise
     * open so a retry can offer what did not land; the rows that did land no longer offer anything,
     * because the plan has moved past the work that earned them. A recovery hold returns before the
     * write and is the third ending: no step, a stated reason, and the exercise finished (N377).
     */
    @Suppress("ReturnCount")
    private suspend fun applyAutoProgression(
        sessionExerciseId: String,
        row: SessionExerciseRow,
    ) {
        val question = pendingProgressionFor(
            sessionExerciseId = sessionExerciseId,
            exerciseName = row.name,
            unit = row.weightUnit,
            prompt = row.progression,
        ).chooseEveryOffer()
        if (question.chosen.isEmpty()) {
            finishWithStallNote(sessionExerciseId, row, question)
            return
        }
        // The gate is read only when there is a step to hold: a session that earned nothing must finish
        // without claiming a hold as the reason for a non-write that would have happened anyway. A held step
        // writes nothing at all, so there is no dialog to skip and no undo to offer; the reason is the only
        // trace, and it is the lifter's own rating.
        val recovery = recoveryVerdictFor(row)
        val hold = recovery.hold
        if (hold != null && recovery.holdsStep) {
            _recoveryHold.value = RecoveryHoldMoment(row.name, hold)
            // The hold is the reason no step was written, but the lift's stall run still grew (N392); the
            // exercise's own row says so while the hold banner above names why.
            finishWithStallNote(sessionExerciseId, row, question)
            return
        }
        val steps = mutableListOf<AutoProgressionStep>()
        val failure = writeAutoProgressionSteps(
            chosen = question.chosen,
            repository = templateRepository,
            onWritten = { steps += it },
        )
        // What landed is shown before a later failure is said (B472): the plan has already moved past
        // those sets, so this note is what says what changed. The exercise stays open for the rest,
        // which is why the failure still returns without finishing.
        if (steps.isNotEmpty()) {
            showAutoStep(
                AutoProgressionMoment(
                    sessionExerciseId = sessionExerciseId,
                    unit = row.weightUnit,
                    sets = autoSets(question, steps),
                    sharedMiss = question.sharedMiss,
                    planEntryId = row.planEntryId,
                ),
            )
        }
        if (failure != null) {
            lastError.value = failure
            return
        }
        // A chosen step the repository accepted nothing for is still a Done that wrote nothing.
        val stallError = if (steps.isEmpty()) showStallNoteIfAny(sessionExerciseId, row, question) else null
        finishExercise(sessionExerciseId, row.progression)
        // A step was taken, so an earlier *Not now* no longer describes this exercise (B310).
        val cleared = workoutRepository.declineProgression(sessionExerciseId, emptySet())
        if (cleared is DataResult.Failure && lastError.value == null) lastError.value = cleared.error
        if (stallError != null && lastError.value == null) lastError.value = stallError
    }

    /**
     * Finishes a *Done* that wrote no step, and says a failed stall read after the finish (N392, B309).
     *
     * `finishExercise` clears the error channel on success, so a read that could not answer is said once
     * the finish has landed — saying it before is saying it to nobody.
     */
    private suspend fun finishWithStallNote(
        sessionExerciseId: String,
        row: SessionExerciseRow,
        question: PendingProgression,
    ) {
        val readError = showStallNoteIfAny(sessionExerciseId, row, question)
        finishExercise(sessionExerciseId, row.progression)
        if (readError != null && lastError.value == null) lastError.value = readError
    }

    /**
     * The note a *Done* that wrote nothing still owes when the lift's stall run is open (ROADMAP N392).
     *
     * A written step is progress and resets the run, so this is only asked on the no-write paths. The read
     * appends the running session to the stored sessions; without it the mark would describe the session
     * before the one that just justified it. A hand-added lift or a session without a template has no mark;
     * a failed read has no mark either, and returns its error so the caller can say it after the finish.
     */
    private suspend fun showStallNoteIfAny(
        sessionExerciseId: String,
        row: SessionExerciseRow,
        question: PendingProgression,
    ): DataError? = when (val read = autoStallRun(row)) {
        is DataResult.Failure -> read.error
        is DataResult.Success -> {
            if (read.data > 0) {
                showAutoStep(
                    AutoProgressionMoment(
                        sessionExerciseId = sessionExerciseId,
                        unit = row.weightUnit,
                        sets = autoSets(question, emptyList()),
                        sharedMiss = question.sharedMiss,
                        planEntryId = row.planEntryId,
                        stallRun = read.data,
                    ),
                )
            }
            null
        }
    }

    /**
     * Every prescribed set as the note reads it back, from the frozen question and what landed (N395).
     *
     * A set whose chosen step landed is [AutoProgressionOutcome.Moved]; one the batch chose but did not write
     * is [AutoProgressionOutcome.NotWritten] — a write failed part-way (B472) or the hold stopped the batch —
     * and one the rule gave no step keeps the question's own reason. Extra work the plan does not name is
     * left out: it is not a plan change, and the note is the read-back of what the plan now holds.
     */
    private fun autoSets(
        question: PendingProgression,
        steps: List<AutoProgressionStep>,
    ): List<AutoProgressionSet> {
        val moved = steps.associateBy { it.number }
        return question.sets.mapIndexedNotNull { index, set ->
            if (set.prompt.planned == null) return@mapIndexedNotNull null
            val number = index + 1
            val step = moved[number]
            val outcome = when {
                step != null -> AutoProgressionOutcome.Moved(step)
                set.direction != null -> AutoProgressionOutcome.NotWritten
                else -> set.prompt.miss?.let { AutoProgressionOutcome.Unchanged(set.prompt, it) }
            }
            outcome?.let {
                AutoProgressionSet(number = number, setId = set.prompt.planned?.setId, outcome = it)
            }
        }
    }

    /** The open no-progress run this *Done* leaves, or the read's failure (N392). */
    // One guard for the four facts the read needs; splitting it would not make the absence clearer.
    @Suppress("ComplexCondition")
    private suspend fun autoStallRun(row: SessionExerciseRow): DataResult<Int> {
        val state = uiState.value
        val templateId = state.sessionTemplateId
        val planEntryId = row.planEntryId
        val sessionId = state.sessionId
        val startedAt = state.startedAtInstant
        if (templateId == null || planEntryId == null || sessionId == null || startedAt == null) {
            return DataResult.Success(0)
        }
        val current = TemplateSession(
            sessionId = sessionId,
            startedAt = startedAt,
            performed = state.exercises.map { sessionRow ->
                PerformedExercise(
                    exerciseId = sessionRow.exerciseId,
                    sets = sessionRow.sets.map { it.toProgressionPerformance() },
                    sessionExerciseId = sessionRow.id,
                    joints = sessionRow.joints,
                )
            },
        )
        return when (val read = stallFinder.stallRunsForTemplate(templateId, current)) {
            is DataResult.Failure -> read
            is DataResult.Success -> DataResult.Success(read.data[planEntryId] ?: 0)
        }
    }

    /**
     * What the day and this exercise's own rating say about its step (ROADMAP N377).
     *
     * The soreness read is the day the session started under, not the newest record, and a record older than
     * the window is not today's. A failed read is the absence of a signal rather than a hold: the gate is
     * advisory, the joint rating on the row still gates, and a storage failure must not strand a workout the
     * way a read that could not answer used to (B422).
     */
    private suspend fun recoveryVerdictFor(row: SessionExerciseRow): RecoveryVerdict {
        val start = uiState.value.startedAtInstant ?: return RecoveryVerdict()
        val zone = uiState.value.sessionZone ?: ZoneId.systemDefault()
        val day = measurementRepository.latestDailyAtOrBefore(start).getOrNull()
        val sore = day
            ?.takeIf { sorenessSpeaksFor(it.measuredAt, start, zone) }
            ?.soreMuscles
            .orEmpty()
        return recoveryVerdict(
            primaryMuscle = row.primaryMuscle,
            secondaryMuscles = row.secondaryMuscles,
            soreMuscles = sore,
            joints = row.joints,
        )
    }

    /** The one on screen, or the next one queued behind it (B402). */
    private fun showAutoStep(moment: AutoProgressionMoment) {
        if (_autoStep.value == null) {
            _autoStep.value = moment
        } else {
            queuedAutoSteps.addLast(moment)
        }
    }

    /**
     * Drops the read-back a removed row owned (ROADMAP N389).
     *
     * A note is drawn only inside the row it names, so one whose row has gone is drawn nowhere: it can be
     * neither read nor undone, and every later batch would queue behind it for the rest of the workout. The
     * removed exercise's queued notes go with it; a different row's next batch is shown.
     */
    private fun forgetAutoStepFor(sessionExerciseId: String) {
        queuedAutoSteps.removeAll { it.sessionExerciseId == sessionExerciseId }
        if (_autoStep.value?.sessionExerciseId == sessionExerciseId) {
            _autoStep.value = queuedAutoSteps.removeFirstOrNull()
        }
    }

    /**
     * The note was read or undone, so the next write's news takes its place (B402).
     *
     * [moment] is the note the action was for. A slow undo that finishes after another action has
     * already advanced must not advance again and pop the moment now on screen (B473).
     */
    private fun advanceAutoStep(moment: AutoProgressionMoment) {
        if (_autoStep.value !== moment) return
        _autoStep.value = queuedAutoSteps.removeFirstOrNull()
    }

    /**
     * Opens the plan the batch changed, at the lift the note names (ROADMAP N396).
     *
     * The note is consumed first: the editor is about to change what the note read back, and a note left
     * behind would state a before → after the plan no longer holds. The editor is pushed, so the session
     * and its rest stay behind it and one back returns (N234). A moment with no plan entry or no session
     * template has nothing to open, and the note does not offer the button there.
     */
    fun onEditAutoStep() {
        val moment = _autoStep.value ?: return
        val templateId = uiState.value.sessionTemplateId ?: return
        advanceAutoStep(moment)
        // The first set the batch moved: the note names one row per set, and the moved one is what the
        // lifter came here to change (N405). A batch with no moved set keeps the block landing.
        val movedSet = moment.sets.firstOrNull { it.outcome is AutoProgressionOutcome.Moved }?.setId
        _autoEdit.value = AutoEditTarget(
            templateId = templateId,
            exerciseId = moment.planEntryId,
            setId = movedSet,
        )
    }

    /** The editor has opened, so the one request is spent (ROADMAP N396). */
    fun onAutoEditHandled() {
        _autoEdit.value = null
    }

    /** The note has been read, so it is not shown again (ROADMAP N299). */
    fun onDismissAutoStep() {
        val moment = _autoStep.value ?: return
        advanceAutoStep(moment)
    }

    /** The hold's reason has been read, so it is not shown again (ROADMAP N377). */
    fun onDismissRecoveryHold() {
        _recoveryHold.value = null
    }

    /**
     * Picks a step on the frozen question (ROADMAP N74).
     *
     * [setId] names one set; null means every set that offers [direction], which is the plan whose
     * sets share a target and would otherwise ask for the same tap once per set. A pick is not a
     * write: nothing reaches the plan until [onConfirmProgression], which is what lets a lifter read
     * the whole answer before taking it.
     */
    fun onSelectProgression(setId: String?, direction: ProgressionDirection?) {
        _pendingProgression.update { pending ->
            pending?.let {
                when {
                    // A null direction is the mixed-plan answer: each set's own step (P3.17).
                    direction == null -> it.chooseEveryOffer()
                    setId == null -> it.chooseAll(direction)
                    else -> it.toggle(setId, direction)
                }
            }
        }
    }

    /**
     * Writes every step the lifter picked, then finishes the exercise (ROADMAP N50, N74).
     *
     * **The plan is what changes**: the session's record already says what was done, and N16's living
     * template is what the next run reads (N73). The writes go one planned set at a time, and a
     * failure stops the run with the error on screen and the exercise still open — finishing anyway
     * would say every step was taken. What was already written is marked on the frozen question, so a
     * retry writes only what is left.
     */
    fun onConfirmProgression() {
        val pending = _pendingProgression.value ?: return
        viewModelScope.launch {
            val failure = writeProgressionSteps(pending.chosen, templateRepository) { accepted ->
                _pendingProgression.update { it?.applied(accepted.setId, accepted) }
            }
            if (failure != null) {
                lastError.value = failure
                return@launch
            }
            _pendingProgression.value = null
            val tookAStep = pending.chosen.isNotEmpty()
            finishExercise(
                pending.sessionExerciseId,
                ProgressionPrompt(sets = pending.sets.map { it.prompt }),
            )
            if (tookAStep) {
                // The step was taken, so an earlier *Not now* no longer describes this exercise (B310). A
                // failure here is said rather than hidden, but it cannot undo the accepted steps.
                val cleared = workoutRepository.declineProgression(pending.sessionExerciseId, emptySet())
                if (cleared is DataResult.Failure && lastError.value == null) lastError.value = cleared.error
            }
        }
    }

    /** Closes one exercise and offers the undo every finish offers (ROADMAP N7). */
    private suspend fun finishExercise(
        sessionExerciseId: String,
        prompt: ProgressionPrompt?,
    ) {
        when (val result = workoutRepository.finishExercise(sessionExerciseId)) {
            is DataResult.Success -> {
                lastError.value = null
                pendingFinishedExercise.value = sessionExerciseId
                // The plan's earned set is said after the exercise is stored, so the card and the snackbar
                // cannot disagree about whether the session that earned it counts (N311).
                suggestVolume(sessionExerciseId, prompt)
            }

            is DataResult.Failure -> lastError.value = result.error
        }
    }

    /**
     * Puts a just-finished exercise back into edit, from the snackbar (N7).
     *
     * Checks its subject first (ROADMAP B3): the snackbar can outlive the exercise
     * it refers to, and a doomed write would report `NotFound` about a row the user
     * never asked about.
     */

    fun onDismissFinishUndo() {
        pendingFinishedExercise.value = null
    }

    /**
     * The plan's earned set after a finished exercise, or nothing (ROADMAP N311).
     *
     * The current session's prompt is the same one *Done* judged, so the suggestion and the question read
     * the session the same way. A deload workout earns no set (the week is the point), and a failed read is
     * silent: the finish is stored, and the card on the plan screen reports the durable answer.
     */
    private suspend fun suggestVolume(sessionExerciseId: String, prompt: ProgressionPrompt?) {
        val templateId = uiState.value.sessionTemplateId
        val row = uiState.value.exercises.firstOrNull { it.id == sessionExerciseId }
        // The prompt Done judged, or the row's own when no question was asked (B437); no row means
        // there is nothing to offer.
        val current = prompt ?: row?.progression ?: return
        if (row == null) return
        val planEntryId = row.planEntryId
        val suggestion = if (uiState.value.isDeloadWorkout || templateId == null || planEntryId == null) {
            null
        } else if (recoveryVerdictFor(row).holdsAdd) {
            // N377: a held add is withheld here. The step was the auto path's to hold; this is the volume
            // half, the only place a session can add a set, and the gate withholds the suggestion rather
            // than a write.
            null
        } else {
            planVolumeFinder
                .doneSuggestion(
                    templateId,
                    planEntryId,
                    current,
                    row.sets.map { it.toProgressionPerformance() },
                )
                .getOrNull()
        }
        if (suggestion != null) _volumeSuggestion.value = suggestion
    }

    /** Adds the offered set to the plan; undoable from the same snackbar (N311). */
    fun onAddVolume() {
        val suggestion = _volumeSuggestion.value ?: return
        if (volumeAddInFlight) return
        volumeAddInFlight = true
        viewModelScope.launch {
            try {
                when (val write = templateRepository.addSet(suggestion.templateExerciseId, suggestion.edit)) {
                    is DataResult.Success -> {
                        // Only this suggestion goes (B438): one that arrived meanwhile is the next decision.
                        if (_volumeSuggestion.value === suggestion) _volumeSuggestion.value = null
                        lastError.value = null
                        _volumeUndo.value = write.data
                    }

                    is DataResult.Failure -> {
                        // The card goes too: retrying would need a second snackbar with the same text, and
                        // the message-keyed effect coalesces it (B438). The next Done can offer it again.
                        if (_volumeSuggestion.value === suggestion) _volumeSuggestion.value = null
                        lastError.value = write.error
                    }
                }
            } finally {
                volumeAddInFlight = false
            }
        }
    }

    fun onUndoVolume() {
        val id = _volumeUndo.value ?: return
        if (volumeUndoInFlight) return
        volumeUndoInFlight = true
        viewModelScope.launch {
            try {
                when (val write = templateRepository.removeSet(id)) {
                    is DataResult.Success -> {
                        if (_volumeUndo.value == id) _volumeUndo.value = null
                        lastError.value = null
                    }

                    is DataResult.Failure -> lastError.value = write.error
                }
            } finally {
                volumeUndoInFlight = false
            }
        }
    }

    fun onDismissVolume() {
        _volumeSuggestion.value = null
    }

    fun onDismissVolumeUndo() {
        _volumeUndo.value = null
    }

    /**
     * Writes how an exercise felt, at any time (ROADMAP N10).
     *
     * The exercise's own rating row is the **only** way in: N50 took the rating off the Done path, so
     * this is reached when the lifter reaches for it rather than handed over on the way out. The
     * rating stays editable for as long as the session is.
     */
    fun onRateExercise(
        sessionExerciseId: String,
        muscleFeel: Level?,
        joints: List<JointPain>,
    ) {
        viewModelScope.launch {
            handle(
                workoutRepository.rateExercise(
                    sessionExerciseId = sessionExerciseId,
                    muscleFeel = muscleFeel,
                    joints = joints,
                ),
            )
        }
    }

    /** Reopens a done exercise from its own button (N7). */
    /**
     * Puts a done exercise back into edit (N7): from its own button, or from the
     * snackbar's undo, which is why both go through here rather than through two
     * paths that could drift apart.
     */
    fun onReopenExercise(sessionExerciseId: String) {
        // Reopening *is* the undo, so the offer goes with it: the state already answers
        // "is it still in the session?", which is why the separate wrapper for the banner
        // was a second name for one operation.
        pendingFinishedExercise.value = null
        // A Done taken back cannot still be earning a set (B430): the queued suggestion goes with it.
        _volumeSuggestion.value = null
        // Reopening something that is gone — undone twice, or removed meanwhile — is reported
        // rather than silently ignored: the guard that used to sit in the undo wrapper is this
        // question, asked where the action now is.
        if (!uiState.value.hasLiveExercise(sessionExerciseId)) {
            lastError.value = GONE_FROM_SESSION
            return
        }
        viewModelScope.launch {
            when (val result = workoutRepository.reopenExercise(sessionExerciseId)) {
                is DataResult.Success -> lastError.value = null
                is DataResult.Failure -> lastError.value = result.error
            }
        }
    }

    /**
     * Logs one set, exactly as the fields that stated it say (ROADMAP N59, restoring B7).
     *
     * N51 made logging *be* the editor and left a set that differed from the prefill to be corrected
     * afterwards; N59 reversed that, because the next set's values are fields on the exercise block
     * now. So this takes what those fields hold rather than what the row happened to offer: the button
     * beside them writes the set on screen, and the editor is what correcting an already-logged set
     * opens. The role travels in the same value (N19, N14) — a set is what it was performed as, and
     * one field carries that.
     */
    fun onLogSet(sessionExerciseId: String, edit: SetEdit) {
        val row = uiState.value.exercises.firstOrNull { it.id == sessionExerciseId } ?: return
        // A tap inside the write is the same set, not a second one (B273). The write's own mutex orders
        // the turn it takes; this is what stops two identical rows being queued for that turn.
        if (loggingSetFor == sessionExerciseId) return
        loggingSetFor = sessionExerciseId
        viewModelScope.launch {
            try {
                writeLoggedSet(row, edit)
            } finally {
                loggingSetFor = null
            }
        }
    }

    /** The row whose set is being written, so a second tap before it lands is ignored (B273). */
    private var loggingSetFor: String? = null

    /**
     * Resolves the snapshot once, then writes the set (ROADMAP N219, B251).
     *
     * The load is resolved before the write and travels with it. With nothing on record — or a weigh-in
     * more than a month old — the set is **held** while the lifter says what they weigh, rather than
     * written as zero; and a read that failed is not "no weight on record": it is said, and nothing is
     * written.
     */
    /**
     * Says a record the moment it happens, or nothing (ROADMAP N23).
     *
     * A record noticed a week later in a list is a record nobody feels, so it is announced from the write
     * that produced it: the role goes in, or a heavy warm-up raises a best (B17), and what it beat is read
     * from the *merged* view, because the bar may have been set earlier in this same session — saying "the
     * first time at this rep count" then would be false while claiming a record over that very set (B18).
     * A **bodyweight** set claims nothing (B246): its belt is not the lift. **A stronger set already on
     * record stays the announcement** (N374): a best at more reps with at least this weight is a better
     * performance, so the lower-rep best is not announced — while the record itself is still stored, because
     * records derive from the sets and only the banner is withheld.
     */
    private fun announceRecord(row: SessionExerciseRow, against: PersonalRecords?, edit: SetEdit) {
        recordFor(row, against, edit)?.let { _personalRecord.value = it }
    }

    /** The record to announce, or null when the set is none, is bodyweight, or a stronger best stands (N374). */
    private fun recordFor(
        row: SessionExerciseRow,
        against: PersonalRecords?,
        edit: SetEdit,
    ): PersonalRecordMoment? = when {
        against == null || row.isBodyweight -> null
        !against.isRecord(edit.reps, edit.weightGrams, edit.setType) -> null
        // A record at more reps and at least this weight already dominates the set; the record itself is
        // still stored, because records derive from the sets and only the banner is withheld.
        against.dominatedAt(edit.reps, edit.weightGrams) -> null
        else -> PersonalRecordMoment(
            exerciseName = row.name,
            reps = edit.reps,
            weightGrams = edit.weightGrams,
            previousBestGrams = against.bestAt(edit.reps),
            weightUnit = row.weightUnit,
        )
    }

    private suspend fun writeLoggedSet(row: SessionExerciseRow, edit: SetEdit) {
        var bodyweight: Long? = null
        if (row.isBodyweight) {
            when (val read = newestWeight(measurementRepository)) {
                is DataResult.Failure -> {
                    lastError.value = read.error
                    return
                }

                is DataResult.Success -> {
                    val latest = read.data
                    if (latest == null || latest.isStale(timeSource.now())) {
                        _bodyweightPrompt.value = PendingBodyweight(
                            sessionExerciseId = row.id,
                            exerciseName = row.name,
                            edit = edit,
                            staleDays = latest?.ageInDays(timeSource.now()),
                        )
                        return
                    }
                    bodyweight = latest.grams
                }
            }
        }
        val sessionExerciseId = row.id
        // **One set is written at a time** (ROADMAP N23, B118, B126, B129): the comparison, the write
        // and the banner that follows it are one step, so neither a second tap nor an edit or delete
        // beside it can move the picture this compared against.
        writingASet.withLock {
            // Read *before* the set is written (ROADMAP N23, B118): the set being logged is not history.
            val against = recordsAgainst(row)
            _personalRecord.value = null

            val result = workoutRepository.logSet(
                sessionExerciseId = sessionExerciseId,
                reps = edit.reps,
                weightGrams = edit.weightGrams,
                // What the fields hold is what *Log set* writes (N59, N6). Leaving these out is what
                // made every inline set come back with no effort recorded.
                rpeHalves = edit.rpeHalves,
                note = edit.note,
                setType = edit.setType,
                assistanceGrams = edit.assistanceGrams,
                bodyweightGrams = bodyweight,
                durationSeconds = edit.durationSeconds,
            )
            handle(result)
            if (result is DataResult.Success) {
                announceRecord(row, against, edit)

                // ROADMAP N24: in a superset the rest belongs to the round, not the set, so
                // it waits until nothing else in the group is behind. Resting here would
                // defeat the pairing the user just asked for.
                // And the group's own rest waits for the run to close (N79): a rung has no rest of its
                // own between it and the next, because the point of a drop, cluster or partial-reps set
                // is that the sets follow each other.
                // A failed attempt is a performed row but not a plan place (N329, N365): counting it
                // started a rest between an anchor and its drop.
                val runContinues = row.sets.count { it.setType.occupiesAPlanPlace } in row.runContinuesAfter
                if (!runContinues && uiState.value.roundIsCompleteFor(row)) {
                    // The group's own rest wins in a superset, then this exercise's, then the
                    // app setting (ROADMAP N5, N21, B15). Taking the rest from whichever member
                    // happened to close the round made the wait depend on the order the user
                    // logged in — the same round resting differently every time round — and the
                    // settled rule is the group's longest, so the pair is paced by its slowest
                    // member.
                    val rest = uiState.value.longestRestInRound(row)
                        ?: row.restSeconds
                        ?: defaultRestSeconds.value
                    // Off means the timer is genuinely not running (N44): the end instant is simply
                    // never written, and the screen shows the prescription as a fixed label instead.
                    if (restTimerEnabled.value) startRest(rest)
                }
            }
        }
    }

    /**
     * What the set about to be logged is judged against: history, plus every set this session has already
     * logged **for the movement** (ROADMAP N23, B118).
     *
     * History is read with the live session **excluded** — the set being logged is not history, and neither
     * is any other set of this workout — so what the session has already done is the other half of the
     * comparison, and without it the same record is announced on every set that repeats it. That half is
     * every row of the movement rather than the row being written to: a plan may name a movement twice
     * (N54), and a set on the second row is history for the first (B118).
     *
     * Read from the repository rather than from the screen's state, because a state that has not caught up
     * with the set just written would do the same thing one set in. Null when the history read failed, which
     * leaves the screen making no claim either way rather than a false one.
     */
    private suspend fun recordsAgainst(row: SessionExerciseRow): PersonalRecords? {
        val records = when (
            val read = workoutRepository.personalRecords(
                exerciseId = row.exerciseId,
                excludingSessionId = uiState.value.sessionId,
            )
        ) {
            is DataResult.Success -> read.data
            is DataResult.Failure -> null
        } ?: return null

        val movementRowIds = uiState.value.exercises
            .filter { it.exerciseId == row.exerciseId }
            .mapTo(mutableSetOf()) { it.id }
        val loggedForMovement = uiState.value.sessionId
            ?.let { workoutRepository.observeSets(it).first() }
            .orEmpty()
            .filter { it.sessionExerciseId in movementRowIds }

        return records.mergedWith(
            PersonalRecords.from(
                loggedForMovement.map {
                    PerformedSetSpec(
                        role = it.setType,
                        weightGrams = it.weightGrams,
                        assistanceGrams = it.assistanceGrams,
                        reps = it.reps,
                    )
                },
            ),
        )
    }

    /**
     * Joins this exercise to the one above it in a superset, or leaves the group (N24).
     *
     * Pairing with the previous exercise is the only gesture that needs no new screen: the
     * order is already on screen, and "these two, together" is what a tap on the second one
     * means.
     */
    fun onToggleSuperset(sessionExerciseId: String) {
        val ordered = uiState.value.exercises
        val index = ordered.indexOfFirst { it.id == sessionExerciseId }
        if (index < 0) return
        val me = ordered[index]
        val previous = ordered.getOrNull(index - 1)

        val group = when {
            // Already grouped: leaving takes the whole group apart, because a group of one is
            // not a group and half a superset is a state nobody asked for.
            me.supersetGroup != null -> null
            previous?.supersetGroup != null -> previous.supersetGroup
            previous != null -> (ordered.mapNotNull { it.supersetGroup }.maxOrNull() ?: 0) + 1
            else -> null
        }

        viewModelScope.launch {
            // Leaving takes the whole group apart, because a group of one is not a group and
            // half a superset is a state nobody asked for; joining pulls the exercise above in,
            // because a superset is at least two exercises.
            val changed = if (group == null) {
                ordered.filter { it.supersetGroup == me.supersetGroup }.map { it.id }
            } else {
                listOf(sessionExerciseId) + listOfNotNull(previous?.takeIf { it.supersetGroup == null }?.id)
            }
            // One write for the whole group: a partial one would leave half a superset, which is
            // the state this action exists to avoid (ROADMAP B27).
            handle(workoutRepository.setSupersetGroup(changed, group))
        }
    }

    fun onUpdateSet(
        setId: String,
        reps: Int,
        weightGrams: Long,
        rpeHalves: Int? = null,
        note: String? = null,
        setType: SetType = SetType.NORMAL,
        assistanceGrams: Long = 0,
        durationSeconds: Int? = null,
    ) {
        viewModelScope.launch {
            // An edit moves a set a log's comparison may be reading, so it takes its turn with logging
            // (ROADMAP B129). The edit itself compares nothing.
            writingASet.withLock {
                // A new edit is a new answer (B340): the previous Written(setId) is equal to this one,
                // so leaving it in place would let the StateFlow conflate the next success and never
                // re-run the effect that closes the editor.
                setWrite.value = null
                // The banner names the record the set was; an edit or a delete can make that false (B290).
                _personalRecord.value = null
                val result = workoutRepository.updateSet(
                    setId = setId,
                    reps = reps,
                    weightGrams = weightGrams,
                    rpeHalves = rpeHalves,
                    note = note,
                    setType = setType,
                    assistanceGrams = assistanceGrams,
                    durationSeconds = durationSeconds,
                )
                handle(result)
                setWrite.value = when (result) {
                    is DataResult.Success -> WriteOutcome.Written(setId)
                    is DataResult.Failure -> WriteOutcome.Refused(setId, result.error)
                }
            }
        }
    }

    fun onDeleteSet(setId: String) {
        val set = setsState.value.firstOrNull { it.id == setId } ?: return
        viewModelScope.launch {
            // A delete removes a set a log's comparison may be reading, for the same reason (ROADMAP B129).
            writingASet.withLock {
                // Deleting the set can delete the record it announced (B290).
                _personalRecord.value = null
                when (val result = workoutRepository.deleteSet(set.id)) {
                    is DataResult.Success -> pendingUndo.value = set
                    is DataResult.Failure -> lastError.value = result.error
                }
            }
        }
    }

    /**
     * Restores a deleted set.
     *
     * Re-logging appends it rather than restoring its original index — the values
     * come back, the position may not. That is the honest limit of an undo backed
     * by a soft delete, and better than pretending the row was never touched.
     */
    fun onUndoDelete() {
        val set = pendingUndo.value ?: return
        pendingUndo.value = null
        // The reason this reports rather than no-ops (ROADMAP B3): the set can only
        // come back onto a live exercise, and the repository's loggable guard would
        // otherwise refuse the write and leave the user with nothing on screen —
        // the reported bug was exactly this, with the Undo still visible.
        // The write's own question (B160), not "is the row still listed": a finished exercise is still listed
        // and still refuses a set, so asking presence alone let the tap through to a refused write and a
        // sentence about a workout that is open.
        if (uiState.value.exercises.none { it.id == set.sessionExerciseId && !it.isFinished }) {
            lastError.value = GONE_FROM_SESSION
            return
        }
        viewModelScope.launch {
            // An undo writes a set, so it takes its turn with logging (B134): without the lock the
            // restored row can land between a log's two reads and be missed, or announced as beaten.
            writingASet.withLock {
                handle(
                    workoutRepository.logSet(
                        sessionExerciseId = set.sessionExerciseId,
                        reps = set.reps,
                        weightGrams = set.weightGrams,
                        // An undo puts back the set that was deleted, help included (B7) — and what the row
                        // said about itself, which is its RPE and comment (N6).
                        rpeHalves = set.rpeHalves,
                        note = set.note,
                        setType = set.setType,
                        assistanceGrams = set.assistanceGrams,
                        bodyweightGrams = set.bodyweightGrams,
                        durationSeconds = set.durationSeconds,
                    ),
                )
            }
        }
    }

    fun onDismissUndo() {
        pendingUndo.value = null
    }

    /**
     * Answers the bodyweight prompt (ROADMAP N219): the weight is saved, then the held set is logged.
     *
     * The weigh-in is written as **today's measurement** rather than onto the set alone, so Measurements,
     * statistics and the weight goal all read one value — and the set snapshots it, so a later correction
     * changes the record of the body without rewriting what was lifted.
     */
    fun onBodyweightTaken(grams: Long) {
        val pending = _bodyweightPrompt.value ?: return
        if (grams <= 0L) return
        viewModelScope.launch {
            when (val saved = saveTodayWeight(measurementRepository, timeSource.now(), grams)) {
                is DataResult.Success -> {
                    _bodyweightPrompt.value = null
                    // The lookup inside onLogSet now finds it, which keeps one write path for a set.
                    onLogSet(pending.sessionExerciseId, pending.edit)
                }

                is DataResult.Failure -> {
                    _bodyweightPrompt.value = null
                    lastError.value = saved.error
                }
            }
        }
    }

    /** The prompt was dismissed: the set is not logged, and nothing is written (ROADMAP N219). */
    fun onDismissBodyweightPrompt() {
        _bodyweightPrompt.value = null
    }

    /**
     * Writes the readiness note (ROADMAP N4), from the row in the workout header — the only way in since N140
     * retired the prompt a new session used to open with. A null or blank note clears it.
     *
     * Soreness is not part of this any more (N113): it is recorded with the day, in measurements.
     */
    fun onSaveReadinessNote(note: String?) {
        val sessionId = uiState.value.sessionId ?: return
        viewModelScope.launch {
            when (val result = workoutRepository.setReadiness(sessionId, note)) {
                is DataResult.Success -> {
                    lastError.value = null
                }

                is DataResult.Failure -> lastError.value = result.error
            }
        }
    }

    /** Ends the running rest without waiting for it (ROADMAP P1.4). */
    fun onSkipRest() {
        viewModelScope.launch {
            handle(workoutRepository.clearRest())
        }
    }

    fun onAdjustRest(deltaSeconds: Int) {
        viewModelScope.launch {
            // No scheduling branch: the rest is in-app only now (ROADMAP N26), so a success has
            // nothing left to do beyond the end instant the repository just wrote.
            handle(workoutRepository.adjustRest(deltaSeconds))
        }
    }

    /**
     * Finishes the workout, with the comment the prompt collected (ROADMAP N11).
     *
     * A null or blank [note] writes nothing at all, so an empty *Save* and the
     * dialog's own dismissal write the same thing — there is no second
     * representation of "no comment" to get out of step.
     */
    fun onFinish(note: String? = null) {
        viewModelScope.launch {
            val sessionId = uiState.value.sessionId
            if (sessionId == null) {
                lastError.value = DataError.NotFound
                return@launch
            }
            if (!note.isNullOrBlank()) {
                val written = workoutRepository.setWorkoutNotes(sessionId, note)
                if (written is DataResult.Failure) {
                    // The comment is not worth losing the workout over, but it must
                    // not disappear silently either.
                    lastError.value = written.error
                    return@launch
                }
            }
            // Read *before* finishing: the state describes the live session, so once the workout is
            // stored its rows leave the flow. Both notices are about the workout that was just trained.
            val templateId = uiState.value.sessionTemplateId
            val calibration = calibrationNotices()
            val recoveries = recoveryNotices(templateId)
            // The movements this session trained, read before the finish closes it (B442): the stored
            // session rows, because the live state has already dropped the ones it was drawing.
            val trained = sessionExercises.first().map { it.exerciseId }.toSet()

            when (val result = workoutRepository.finishSession(sessionId)) {
                is DataResult.Success -> {
                    lastError.value = null
                    // The order is fixed: find-the-weight first (N309), then joint pain (N377), then stalls
                    // (N305, N310). Each step hands the rest to the next, so one answer never drops another.
                    val decisions = finishDecisions(templateId, trained, recoveries)
                    if (calibration.notices.isEmpty() && calibration.error == null) {
                        showNextDecisions(decisions)
                    } else {
                        pendingDecisions.value = decisions
                        // Empty notices with a read error is not a prompt (N371): a non-null empty list
                        // drew a title-only dialog with no buttons under the error's own dialog.
                        _calibrationNotice.value = calibration.notices.ifEmpty { null }
                        _calibrationReadError.value = calibration.error
                    }
                }

                is DataResult.Failure -> lastError.value = result.error
            }
        }
    }

    /**
     * Makes this session an activity, or a workout again (ROADMAP N141).
     *
     * Written straight through like every other session write: the lifter chose it, and a failure has to be
     * visible rather than leaving the screen disagreeing with the store.
     */
    fun onSetActivity(activity: Activity?) {
        val sessionId = uiState.value.sessionId ?: return
        viewModelScope.launch {
            when (val result = workoutRepository.setSessionActivity(sessionId, activity)) {
                is DataResult.Success -> lastError.value = null
                is DataResult.Failure -> lastError.value = result.error
            }
        }
    }

    /** Stores an activity's optional duration/distance, or clears them (N293). */
    fun onSetActivityMetrics(durationSeconds: Int?, distanceMeters: Long?) {
        val sessionId = uiState.value.sessionId ?: return
        viewModelScope.launch {
            when (val result = workoutRepository.setActivityMetrics(sessionId, durationSeconds, distanceMeters)) {
                is DataResult.Success -> {
                    lastError.value = null
                    // N413: the fields stay on screen, so the saved write needs a visible answer.
                    _activityMetricsSavedToken.update { it + 1 }
                }

                is DataResult.Failure -> lastError.value = result.error
            }
        }
    }

    /**
     * The confirmation for [token] has been shown, so a later screen visit does not repeat it (N413).
     *
     * The token is checked because the screen can leave mid-snackbar and acknowledge an older write after a
     * newer one has already raised its own token; the newer notice must survive that.
     */
    fun onActivityMetricsSavedShown(token: Int) {
        _activityMetricsSavedToken.update { current -> if (current == token) 0 else current }
    }

    /** Dismisses the stall notice, which is what actually closes the screen (ROADMAP N305). */
    fun onDismissStallNotice() {
        _stallNotice.value = null
        _stallProgramId.value = null
        closeSession()
    }

    /**
     * The plan's marked exercises, with the session's performed work sets by place (N309), and the read's
     * failure when there was one (B452).
     *
     * A failure is not silently "no marked plans": the finish says so once and then carries on, because the
     * stored workout must not become unclosable (B422's rule).
     */
    private suspend fun calibrationNotices(): CalibrationRead {
        val templateId = uiState.value.sessionTemplateId ?: return CalibrationRead(emptyList(), null)
        val read = dataResultOf {
            val plan = templateRepository.observeExercises(templateId).first()
            val sets = templateRepository.observeSets(templateId).first()
            // Resolve each plan row to the session row it follows, by occurrence (B428): a plan that names
            // the same movement twice must not pair both entries with the first row's performed sets.
            val planEntries = planEntriesFor(sessionExercises.first(), plan)
            val entryToSession = planEntries.entries.associate { (sessionId, entry) -> entry.id to sessionId }
            plan.filter { it.calibrationPending }.mapNotNull { exercise ->
                // A substituted row did not train the plan's movement (decision 6a); it says nothing here.
                val rowId = entryToSession[exercise.id] ?: return@mapNotNull null
                val row = uiState.value.exercises.firstOrNull { it.id == rowId }
                    ?: return@mapNotNull null
                val performed = row.sets.filter { it.setType.recordsEffort }
                val planned = sets.filter {
                    it.templateExerciseId == exercise.id && it.role.recordsEffort
                }
                val count = minOf(performed.size, planned.size)
                // The top is the hardest set's *signed* load (B450): an assisted set stores weight 0, so its
                // weight alone cannot tell -20 from -10, and the least help is the best set.
                val top = performed.maxByOrNull { it.weightGrams - it.assistanceGrams } ?: return@mapNotNull null
                if (count == 0) return@mapNotNull null
                CalibrationNotice(
                    templateExerciseId = exercise.id,
                    exerciseName = row.name,
                    setCount = count,
                    topWeightGrams = top.weightGrams,
                    topAssistanceGrams = top.assistanceGrams,
                    weightUnit = row.weightUnit,
                    // Extra sets are N311's business, not the calibration's: the plan's places only (6a).
                    targets = (0 until count).map { index ->
                        CalibrationTarget(
                            setId = planned[index].id,
                            weightGrams = performed[index].weightGrams,
                            assistanceGrams = performed[index].assistanceGrams,
                        )
                    },
                )
            }
        }
        return when (read) {
            is DataResult.Success -> CalibrationRead(read.data, null)
            is DataResult.Failure -> CalibrationRead(emptyList(), read.error)
        }
    }

    /** Adopts every logged work set's load and clears the marker (N309). */
    fun onUseCalibration(notice: CalibrationNotice) {
        viewModelScope.launch {
            when (val read = templateRepository.calibrateExercise(notice.templateExerciseId, notice.targets)) {
                is DataResult.Success -> removeCalibration(notice)
                is DataResult.Failure -> {
                    _calibrationError.value = notice
                    lastError.value = read.error
                }
            }
        }
    }

    /** Leaves the plan weightless and clears the marker (N309). */
    fun onSkipCalibration(notice: CalibrationNotice) {
        viewModelScope.launch {
            when (val read = templateRepository.setCalibration(notice.templateExerciseId, false)) {
                is DataResult.Success -> removeCalibration(notice)
                is DataResult.Failure -> {
                    _calibrationError.value = notice
                    lastError.value = read.error
                }
            }
        }
    }

    /**
     * The failure's way out (B422): close this notice without a write, leaving its marker pending so the
     * next finish asks again. Without it a persistent storage failure made a stored workout unclosable.
     */
    fun onCloseCalibration(notice: CalibrationNotice) {
        _calibrationError.value = null
        removeCalibration(notice)
    }

    /** The unreadable plans were acknowledged; the finish carries on with the next card or its close (B452). */
    fun onDismissCalibrationReadError() {
        _calibrationReadError.value = null
        if (_calibrationNotice.value.isNullOrEmpty()) {
            val decisions = pendingDecisions.value
            pendingDecisions.value = null
            showNextDecisions(decisions)
        }
    }

    private fun removeCalibration(notice: CalibrationNotice) {
        if (_calibrationError.value?.templateExerciseId == notice.templateExerciseId) {
            _calibrationError.value = null
        }
        val remaining = _calibrationNotice.value.orEmpty()
            .filterNot { it.templateExerciseId == notice.templateExerciseId }
        _calibrationNotice.value = remaining.ifEmpty { null }
        if (remaining.isEmpty()) {
            val decisions = pendingDecisions.value
            pendingDecisions.value = null
            showNextDecisions(decisions)
        }
    }

    /**
     * The finish's fixed order: the joint-pain notices, then the stall card, then the close (N377, N305,
     * N310).
     *
     * The notices are asked **one at a time** (N377): a Deload/Replace hands one lift to the plan editor and
     * the queue carries the rest to the next card, so two painful joints are not one answer and a lost second.
     * A batch with none ends the workout, which is the only path that closes here.
     */
    private fun showNextDecisions(decisions: FinishDecisions?) {
        if (decisions == null) {
            closeSession()
            return
        }
        if (decisions.recoveries.isNotEmpty()) {
            _stallProgramId.value = decisions.programId
            pendingStallNotice.value = decisions.stalls.takeIf { it.isNotEmpty() }
                ?.let { FinishStalls(decisions.programId, it) }
            pendingRecoveries = decisions.recoveries
            _recoveryNotice.value = listOf(decisions.recoveries.first())
            return
        }
        if (decisions.stalls.isNotEmpty()) {
            showStalls(FinishStalls(decisions.programId, decisions.stalls))
        } else {
            closeSession()
        }
    }

    private fun showStalls(notice: FinishStalls) {
        _stallProgramId.value = notice.programId
        _stallNotice.value = notice.stalls
    }

    /** The joint-pain card's Done: the next notice follows, then the stall card (N377, N305). */
    fun onDismissRecovery() = finishRecovery()

    /** The joint-pain card's Deload: the same hand-off the stall card uses (N377, N310). */
    fun onDeloadRecovery(notice: RecoveryNotice) = handOffRecovery(notice, replace = false)

    /** The joint-pain card's Replace: the same hand-off (N377, N310). */
    fun onReplaceRecovery(notice: RecoveryNotice) = handOffRecovery(notice, replace = true)

    private fun finishRecovery() {
        _recoveryNotice.value = null
        pendingRecoveries = pendingRecoveries.drop(1)
        val next = pendingRecoveries.firstOrNull()
        if (next != null) {
            _recoveryNotice.value = listOf(next)
            return
        }
        val stall = pendingStallNotice.value
        pendingStallNotice.value = null
        if (stall == null) closeSession() else showStalls(stall)
    }

    private fun handOffRecovery(notice: RecoveryNotice, replace: Boolean) {
        val programId = _stallProgramId.value ?: return
        _recoveryNotice.value = null
        // The answered notice leaves the queue; the rest wait for the plan hand-off to be handled, and the
        // program id stays because the next notice's hand-off needs it.
        pendingRecoveries = pendingRecoveries.drop(1)
        _planHandOff.value = PlanHandOff(
            programId = programId,
            templateId = notice.templateId,
            templateExerciseId = notice.templateExerciseId,
            replace = replace,
            returnsForNext = true,
        )
    }

    /** The finish's Deload: hand the plan screen the target it must open (N310); the plan edits, not this. */
    fun onDeloadStall(stall: PlanStall) = handOff(stall, replace = false)

    /** The finish's Replace: the same hand-off, to the plan's replace sheet (N310). */
    fun onReplaceStall(stall: PlanStall) = handOff(stall, replace = true)

    private fun handOff(stall: PlanStall, replace: Boolean) {
        val programId = _stallProgramId.value ?: return
        _stallNotice.value = null
        _stallProgramId.value = null
        _planHandOff.value = PlanHandOff(programId, stall.templateId, stall.templateExerciseId, replace)
    }

    fun onPlanHandOffHandled() {
        _planHandOff.value = null
        val next = pendingRecoveries.firstOrNull()
        if (next != null) {
            _recoveryNotice.value = listOf(next)
            return
        }
        val stall = pendingStallNotice.value ?: return
        pendingStallNotice.value = null
        showStalls(stall)
    }

    /**
     * What the finish owes, or null when it owes nothing (ROADMAP N305, N377).
     *
     * Only a workout of an **active weekly** program is told: the notice is for a plan being followed, and
     * the deload it points at belongs to a program the lifter runs. Only a stall that **just** reached three is
     * told, so the dialog does not become a popup after every session it stays stuck; the program screen and
     * the weekly review carry it from there. A failed read answers no stalls for the same reason: the workout
     * is finished and stored, and an advisory notice must not strand it — the durable surfaces report the error.
     *
     * The joint-pain recoveries join the same batch (N377): they owe the same card, and they must survive the
     * calibration prompt in front of it.
     */
    private suspend fun finishDecisions(
        templateId: String?,
        trained: Set<String>,
        recoveries: List<RecoveryNotice>,
    ): FinishDecisions? {
        val program = templateId
            ?.let { programRepository.activeWeeklyProgramForTemplate(it) }
            ?.getOrNull()
        val stalls = templateId
            ?.let { stallFinder.stallsForTemplate(it).getOrNull() }
            // Only a movement this session trained (B442): a run of three survives a workout of the
            // template that did not train the lift, and the next one must not claim it just reached three.
            ?.filter { it.sessions == STALL_SESSIONS && it.exerciseId in trained }
            .orEmpty()
        return if (program == null || (stalls.isEmpty() && recoveries.isEmpty())) {
            null
        } else {
            FinishDecisions(program, stalls, recoveries)
        }
    }

    /**
     * The lifts whose joint pain is severe enough for the deload/replace question (ROADMAP N377).
     *
     * Read from the live rows before the session closes, and only for a plan row: a lift added by hand has no
     * prescription to lighten, and a substituted row is not the plan's movement.
     */
    private fun recoveryNotices(templateId: String?): List<RecoveryNotice> {
        val template = templateId ?: return emptyList()
        return uiState.value.exercises.mapNotNull { row ->
            val pain = row.joints
                .filter { it.severity.isAtLeast(JOINT_PAIN_SEVERE_LEVEL) }
                .maxByOrNull { it.severity.rank }
                ?: return@mapNotNull null
            val templateExerciseId = row.planEntryId ?: return@mapNotNull null
            RecoveryNotice(
                exerciseName = row.name,
                templateId = template,
                templateExerciseId = templateExerciseId,
                exerciseId = row.exerciseId,
                pain = pain,
            )
        }.sortedByDescending { it.pain.severity.rank }
    }

    /**
     * What "this workout is over" means, in one place.
     *
     * Every path that closes the screen goes through here. It used to have a second job — cancelling the
     * background rest alert — and the history is kept only as a warning: N11 rewrote `onFinish` and
     * skipped this call, which was silent until a test caught it. The alert is gone (ROADMAP N26), so
     * what remains is the closing, and one path that forgets it still strands the user on a finished
     * workout.
     */
    private fun closeSession() {
        // Nothing of the finish outlives it (B430): a suggestion or an undo must not survive the screen.
        _volumeSuggestion.value = null
        _volumeUndo.value = null
        _calibrationReadError.value = null
        _recoveryHold.value = null
        _recoveryNotice.value = null
        pendingRecoveries = emptyList()
        pendingDecisions.value = null
        pendingStallNotice.value = null
        _stallProgramId.value = null
        _planHandOff.value = null
        _closed.value = true
    }

    fun onDiscard() = write(closeAfterwards = true) { sessionId ->
        workoutRepository.deleteSession(sessionId)
    }

    private suspend fun startRest(seconds: Int) {
        handle(workoutRepository.startRest(seconds))
    }

    /** True while the exercise is still part of the open session's list. */
    private fun handle(result: DataResult<*>) {
        when (result) {
            is DataResult.Success -> lastError.value = null
            is DataResult.Failure -> lastError.value = result.error
        }
    }

    /**
     * Runs [block] against the current session and records the failure, if any.
     *
     * The error is kept in state rather than thrown: a dropped write must be
     * visible to the user, and an exception inside a coroutine would not be.
     */
    private fun write(
        closeAfterwards: Boolean = false,
        block: suspend (String) -> DataResult<Unit>,
    ) {
        val sessionId = uiState.value.sessionId ?: return
        viewModelScope.launch {
            when (val result = block(sessionId)) {
                is DataResult.Success -> {
                    lastError.value = null
                    if (closeAfterwards) closeSession()
                }

                is DataResult.Failure -> lastError.value = result.error
            }
        }
    }

    private companion object {
        /**
         * Reported when an undo's subject has gone. `Invalid` because it is the only
         * error that carries a sentence written for the user, which is what this is
         * — the one case where no write should be attempted at all.
         */
        val GONE_FROM_SESSION = DataError.Invalid("That exercise is no longer in this workout.")

        const val STOP_TIMEOUT_MILLIS = 5_000L

        const val TICK_MILLIS = 1_000L
    }
}
