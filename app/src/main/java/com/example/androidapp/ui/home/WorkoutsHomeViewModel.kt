package com.example.androidapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.TimeSource
import com.example.androidapp.domain.ZoneSource
import com.example.androidapp.domain.model.DeloadWeek
import com.example.androidapp.domain.model.OccurrenceState
import com.example.androidapp.domain.model.PendingOccurrence
import com.example.androidapp.domain.model.ProgramKind
import com.example.androidapp.domain.model.ProgramPhases
import com.example.androidapp.domain.model.ProgramSchedule
import com.example.androidapp.domain.model.ProgramSlot
import com.example.androidapp.domain.model.ScreenDay
import com.example.androidapp.domain.model.SequenceSchedule
import com.example.androidapp.domain.model.WorkoutProgram
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.domain.model.WorkoutTemplate
import com.example.androidapp.domain.model.isDailyOn
import com.example.androidapp.domain.repository.AdherenceRepository
import com.example.androidapp.domain.repository.DeloadRepository
import com.example.androidapp.domain.repository.MeasurementRepository
import com.example.androidapp.domain.repository.ProgramRepository
import com.example.androidapp.domain.repository.TemplateRepository
import com.example.androidapp.domain.repository.WorkoutRepository
import com.example.androidapp.ui.workout.WorkoutClock
import com.example.androidapp.ui.workout.WorkoutFormat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * A workout already in progress.
 *
 * Holds no elapsed time: that ticks, and folding a ticking value into this state
 * would rebuild the list below it once a second — the trap F16 fixed on the workout
 * screen. The clock is a separate flow the button alone reads.
 */
data class ActiveWorkoutInfo(
    val startedAt: Instant,
    val exerciseCount: Int,
)

/**
 * One row of today's plan (ROADMAP P3.3).
 *
 * [id] is the row's own identity — a program slot's id, since a program's slots are the only source
 * of a dated plan (N56). It is deliberately not [templateId]: a program may put the same template in
 * two slots, and a list keyed by template would collide.
 *
 * [slotId] is set only for a program slot, and it is what the session's own history reads for the
 * prefill (N73): the template is what is started, the slot is what it was scheduled as.
 */
data class TodayPlan(
    val id: String,
    val templateId: String,
    val name: String,
    val exerciseCount: Int,
    val slotId: String? = null,
    /**
     * The program the slot belongs to, or null (ROADMAP N127).
     *
     * Read for the preview's subtitle: a day can carry slots from more than one active program (P3.12),
     * and two cards may name the same workout, so the program is what tells them apart.
     */
    val programName: String? = null,
    /**
     * True while the card is one of a built deload week's own days (ROADMAP N147).
     *
     * The row is still a workout to start — that is the point of the plan — but it is not the slot's
     * full session, and the surface says so. It is also why [slotId] is null: a deload day is keyed to
     * the week rather than to a slot, so it offers no substitution.
     */
    val isDeload: Boolean = false,
    /**
     * True while the card is a finite program's next session (ROADMAP N176).
     *
     * It starts like any other card — the slot id travels for the prefill — but it is not a weekly
     * occurrence: it offers no substitution, because that write is keyed to a slot *and a week*
     * ({@link isDeload} is not a slot for the same reason, P3.11).
     */
    val isSequence: Boolean = false,
    /** The session's one-based place in the block, for "Day 4 of 9" (N176). */
    val sequencePosition: Int? = null,
    /** How many sessions the block has. */
    val sequenceLength: Int? = null,
    /** The day the session was due, so the card can say when (N176). */
    val dueDate: LocalDate? = null,
    /** True when [dueDate] is behind today, which is the wording the card uses. */
    val isOverdue: Boolean = false,
    /**
     * The day this workout was scheduled and missed, or null for one that is still today's (ROADMAP N399).
     *
     * A catch-up card is an ordinary plan card otherwise — same preview, same start — so the missed day
     * travels as a field rather than as a second card type, and the subtitle is the only thing that reads it.
     */
    val missedOn: LocalDate? = null,
)

/**
 * The week's oldest miss, offered as a card (ROADMAP N399).
 *
 * [remaining] counts the other misses this week: the card offers one workout, and a week off would
 * otherwise turn home into a list of everything undone. Nothing here marks the miss as seen — it stays
 * missed until a session settles it or a skip is recorded.
 */
data class CatchUpPlan(
    val plan: TodayPlan,
    val remaining: Int,
)

/**
 * What is planned for one workout, read when its card is tapped (ROADMAP N55, N127).
 *
 * [exercises] is empty while the read is in flight and after one that returned nothing — the two are
 * told apart by [isLoading], because "the plan is empty" and "the plan is not read yet" would
 * otherwise read the same on screen.
 */
data class PlannedWorkout(
    val plan: TodayPlan,
    /** The program the plan came from, or null when it belongs to none. */
    val programName: String? = null,
    val exercises: List<String> = emptyList(),
    val isLoading: Boolean = true,
)

/**
 * The next workout either kind of program has, and the day it lands on (ROADMAP N177).
 *
 * A weekly program's next slot is the next weekday in the week that has one; a block's is its next
 * session's due date. Both are read for one sentence, so the earlier of the two wins.
 */
data class NextSession(
    val date: LocalDate,
    val weekday: DayOfWeek,
    val name: String,
)

/**
 * The next scheduled workout in a **weekly** program's week (ROADMAP N177, B200).
 *
 * Strictly after today: the line is only drawn on a day whose plan is empty, so today has no session
 * to name. Each candidate day's plan is asked for — not the raw slots — because a built deload week
 * replaces the week's days: naming a slot the plan dropped would promise a session that is not
 * coming, and miss the deload day that is.
 *
 * **The search covers one whole phase cycle** (ROADMAP N292). A single repeating week's next day is
 * at most seven days away, but an authored week that schedules nothing after today can be followed by
 * another that also schedules nothing, and a fixed seven days would then miss the day that is
 * actually coming. One cycle is enough because the weeks repeat.
 */
internal fun nextWeeklySession(
    programs: List<WorkoutProgram>,
    slots: List<ProgramSlot>,
    today: LocalDate,
    deloadWeeks: List<DeloadWeek> = emptyList(),
    zone: ZoneId = ZoneId.systemDefault(),
): NextSession? {
    // The longest authored cycle among the followed weekly programs; one week when none has phases.
    // A year is the ceiling: a hand-written document can name week 4000, and a rest line is not a
    // reason to walk it.
    val cycleWeeks = programs.filter { it.kind == ProgramKind.WEEKLY }.maxOfOrNull { program ->
        ProgramPhases.weeks(slots.filter { it.programId == program.id }).lastOrNull() ?: 1
    }?.coerceAtMost(MAX_PHASE_CYCLE_WEEKS) ?: 1
    for (offset in 1..(DAYS_IN_WEEK * cycleWeeks)) {
        val date = today.plusDays(offset)
        // A built deload week belongs to the week it was made for (B282): the list read here is *this*
        // week's, so a candidate day in the next one asks the slots — otherwise the last day of a deload
        // week names the deload it is leaving.
        val plans = if (ProgramSchedule.weekStartOf(date) == ProgramSchedule.weekStartOf(today)) {
            deloadWeeks
        } else {
            emptyList()
        }
        // Each candidate day asks the phase its own date falls in (N292): the line can name next
        // week's first day when this week has nothing left, which a weekly program with authored
        // phases makes an ordinary answer rather than a rest week.
        val plan = todaysPlanFor(programs, slots, date, plans, zone).firstOrNull() ?: continue
        return NextSession(date = date, weekday = date.dayOfWeek, name = plan.name)
    }
    return null
}

/** The next session a followed block has, and the day it is due (ROADMAP N177). */
internal fun nextSequenceSession(
    programs: List<WorkoutProgram>,
    schedules: Map<String, SequenceSchedule>,
): NextSession? = programs.mapNotNull { program ->
    val schedule = schedules[program.id] ?: return@mapNotNull null
    val next = schedule.next ?: return@mapNotNull null
    val date = schedule.due ?: return@mapNotNull null
    NextSession(date = date, weekday = date.dayOfWeek, name = next.templateName)
}.minByOrNull { it.date }

/** Whichever of the two comes first, or null when neither does (ROADMAP N177). */
internal fun earlierOf(weekly: NextSession?, sequence: NextSession?): NextSession? =
    listOfNotNull(weekly, sequence).minByOrNull { it.date }

private const val DAYS_IN_WEEK = 7L

/** The longest phase cycle the rest line will walk: a year of authored weeks (ROADMAP N292). */
private const val MAX_PHASE_CYCLE_WEEKS = 52

data class WorkoutsHomeUiState(
    val isLoading: Boolean = true,
    val activeWorkout: ActiveWorkoutInfo? = null,
    /** The device's weekday, for the "Today" heading (ROADMAP N16). */
    val today: DayOfWeek = DayOfWeek.MONDAY,
    /**
     * What is scheduled today: the union of the active programs' slots for this weekday (ROADMAP P3.3,
     * unioned by P3.12).
     *
     * Empty is both a rest day and a day with nothing followed at all; [planIsRestDay] is what tells the
     * two apart (N126), and the surface says which one it is.
     */
    val todaysPlan: List<TodayPlan> = emptyList(),
    /**
     * True when the day had a plan and a finished session has settled all of it (ROADMAP N408).
     *
     * The day's occurrences are read the way adherence reads them, so home stops offering what the calendar
     * already counts as done. It is not a rest day: the work happened, so the empty day says so.
     */
    val todayDone: Boolean = false,
    /** Whether any program is followed, which is what makes an empty day a rest day (ROADMAP N126). */
    val hasActiveProgram: Boolean = false,
    /**
     * The week's oldest missed workout, offered on the screen the day after it was scheduled (ROADMAP N399).
     *
     * A suggestion, not a reschedule: the occurrence stays missed in the record until a session settles it or
     * the day is skipped, and nothing about the program changes. Null when nothing this week was missed —
     * which is every ordinary day.
     */
    val catchUp: CatchUpPlan? = null,
    /**
     * True when a followed program's current week is **exempt** (ROADMAP N300).
     *
     * The week's workouts are still the program's own and are still offered; only its days are left
     * out of the record. The banner says so rather than labelling a full workout *Deload*.
     */
    val isExemptWeek: Boolean = false,
    /**
     * The followed blocks that have no session left, by name (ROADMAP B197).
     *
     * A finished block is not a rest day in the ordinary sense: there is nothing coming, and the
     * screen has to say that rather than "your program schedules nothing today".
     */
    val finishedBlocks: List<String> = emptyList(),
    /**
     * The next session either kind of program has, for the rest line (ROADMAP N177).
     *
     * Informational only: N125 removed the startable next-up row from home on purpose, and naming the
     * workout is not the same as offering it.
     */
    val nextSession: NextSession? = null,
    /** The templates a substitution can choose from (ROADMAP P3.11). */
    val templates: List<WorkoutTemplate> = emptyList(),
    /**
     * Whether today's daily measurement is already recorded (ROADMAP N114).
     *
     * False offers the row that opens the daily form; true is the ordinary state of a day that has been
     * written down, and the row is simply absent — an entry that states only soreness counts (N113), while a
     * tape entry does not, because the two are separate records.
     */
    val todayIsMeasured: Boolean = false,
) {
    /**
     * Whether today is a **rest day** rather than a day with nothing planned (ROADMAP N126).
     *
     * The distinction the plan surface draws, in one place. A program is followed and schedules nothing
     * today, so the day is *rest* — which is the answer on every day for a weekday-less program, never
     * scheduled and never missed. With no program followed there is no schedule to be resting from, and a
     * line that could not tell the two apart would be wrong on one of them every single day.
     */
    val planIsRestDay: Boolean get() = hasActiveProgram && todaysPlan.isEmpty() && !todayDone
}

/**
 * The home screen (ROADMAP N1).
 *
 * Replaces the exercise library as the start destination. The library is a
 * *reference* — you visit it to look something up — so opening the app on it put a
 * catalogue in front of the thing the user came to do.
 */
@OptIn(ExperimentalCoroutinesApi::class)
// A ViewModel's constructor is its ports: one repository per read the screen makes, and the clock and zone
// it captures. The report for N408 added the adherence port, which is the only home read of a finished
// occurrence.
@Suppress("LongParameterList")
@HiltViewModel
class WorkoutsHomeViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val templateRepository: TemplateRepository,
    private val programRepository: ProgramRepository,
    private val deloadRepository: DeloadRepository,
    private val measurementRepository: MeasurementRepository,
    private val adherenceRepository: AdherenceRepository,
    private val timeSource: TimeSource,
    private val zoneSource: ZoneSource = ZoneSource { ZoneId.systemDefault() },
) : ViewModel() {

    private val activeSession = workoutRepository.observeActiveSession()

    /**
     * The plan whose card is being looked at, or null (ROADMAP N55, N127).
     *
     * Separate from [uiState] because it is a transient question about *one* card: folding it in would
     * rebuild the whole list every time a dialog opens, and the list is what the card sits in.
     */
    private val _plannedWorkout = MutableStateFlow<PlannedWorkout?>(null)
    val plannedWorkout: StateFlow<PlannedWorkout?> = _plannedWorkout.asStateFlow()

    /**
     * Reads what one card has planned, and holds it until the dialog closes (ROADMAP N55, N127).
     *
     * A read per tap rather than a flow per card: the dialog is a look at one plan, and keeping a flow
     * open for every card would be a live query behind a field nobody has tapped. The template is read
     * through the same repository the editor uses, so a rename shows here too — N16's living template,
     * seen from the other end.
     */
    fun onOpenPlannedWorkout(plan: TodayPlan) {
        _plannedWorkout.value = PlannedWorkout(
            plan = plan,
            programName = plan.programName,
        )
        viewModelScope.launch {
            val exercises = templateRepository.observeExercises(plan.templateId).first()
            // Only the card that opened it may fill it in: a dialog closed while the read was in
            // flight must not come back.
            _plannedWorkout.update { current ->
                current?.takeIf { it.plan.id == plan.id }?.copy(
                    exercises = exercises.map { it.exerciseName },
                    isLoading = false,
                )
            }
        }
    }

    /** Closes the preview (ROADMAP N55). */
    fun onDismissPlannedWorkout() {
        _plannedWorkout.value = null
    }

    /**
     * Ends the workout in progress without finishing it, so another can be started (ROADMAP N89).
     *
     * The rule lives in [discardActiveSession]; this is the repository it is given.
     */
    suspend fun discardActiveWorkout(): DataResult<Unit> =
        discardActiveSession(activeSession, workoutRepository::deleteSession)

    private val activeWorkout: Flow<ActiveWorkoutInfo?> = activeSession
        .flatMapLatest { session ->
            if (session == null) {
                flowOf(null)
            } else {
                workoutRepository.observeSessionExercises(session.id).map { exercises ->
                    ActiveWorkoutInfo(startedAt = session.startedAt, exerciseCount = exercises.size)
                }
            }
        }

    /**
     * The device's own day, read once when this screen is built (ROADMAP N16).
     *
     * One reading supplies both [today]'s weekday and the week a substitution is recorded
     * against, so the row a lifter taps and the week that write lands in cannot disagree when the
     * clock crosses midnight: a live read for the write and a captured one for the row meant a tap
     * on Sunday's plan could be keyed to Monday's week (P3.11). A screen left open across midnight
     * shows the day it was opened on until it is rebuilt, which is the same accepted staleness the
     * plan's own heading already carries.
     */
    /** The screen-local day and zone, re-read together on resume (N286/B391). */
    private val screenDay = MutableStateFlow(
        ScreenDay(
            date = timeSource.now().atZone(zoneSource.zone()).toLocalDate(),
            zone = zoneSource.zone(),
        ),
    )

    /** The weekday of the current day, for the "Today" heading and the plan it selects. */
    private val today: DayOfWeek get() = screenDay.value.date.dayOfWeek

    /** The Monday of the current day's week, which is the key a deload plan is stored under (N147). */
    private val weekStart: LocalDate get() = ProgramSchedule.weekStartOf(screenDay.value.date)

    /**
     * Every program home follows, in the authored order (ROADMAP P3.12).
     *
     * A list rather than one row: more than one program may be active, and the union of their
     * slots is today's plan. Empty is the state the pins below answer in.
     */
    private val activePrograms: Flow<List<WorkoutProgram>> = programRepository.observeActivePrograms()

    /**
     * The active programs' slots, concatenated in program order (ROADMAP P3.12).
     *
     * Read only while at least one program is active, so a shelf full of programs costs the
     * home screen nothing. The order is the programs' authored order, each program's own slots
     * in their own order; [todaysPlanFor] re-states that ordering rather than trusting it.
     */
    private val activeProgramSlots: Flow<List<ProgramSlot>> = activePrograms
        .flatMapLatest { programs ->
            // A block's weekday is a placement, not a recurrence (N174): its slots are not this week's
            // plan, and reading them here put a block on the calendar every week forever (B194). The
            // weekly surface reads weekly programs, exactly as adherence already does.
            val weekly = programs.filter { it.kind == ProgramKind.WEEKLY }
            if (weekly.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(weekly.map { program -> programRepository.observeSlots(program.id) }) { perProgram ->
                    perProgram.toList().flatten()
                }
            }
        }

    /**
     * The deload plans built for this week (ROADMAP N147).
     *
     * Read only while a program is followed, like the slots: a plan for a program that is not active is
     * not part of today. A program with no plan is absent from the list, which leaves its slots to
     * prescribe what they always did.
     */
    private val deloadWeeks: Flow<List<DeloadWeek>> =
        combine(activePrograms, screenDay) { programs, screen -> programs to screen }
            .flatMapLatest { (programs, screen) ->
                if (programs.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    deloadRepository.observeWeekPlans(ProgramSchedule.weekStartOf(screen.date))
                }
            }

    /**
     * Whether this week is exempt for **every** followed weekly program (ROADMAP N300, B406).
     *
     * The banner speaks for the whole screen, so it may only say "this week is not scored" when that is
     * true of every program that has a scored calendar — a block's days are its own weeks (B398), and a
     * block's mark says nothing about the calendar. One program exempt beside one still scored would
     * make the sentence false, so home stays quiet rather than overclaiming.
     *
     * A mark without a plan is P3.10's original exemption, and home used to have no way to say so; the
     * banner is that sentence, not a second schedule.
     */
    private val exemptWeek: Flow<Boolean> =
        combine(activePrograms, screenDay) { programs, screen -> programs to screen }
            .flatMapLatest { (programs, screen) ->
                val weekly = programs.filter { it.kind == ProgramKind.WEEKLY }
                if (weekly.isEmpty()) {
                    flowOf(false)
                } else {
                    deloadRepository.observeMarkedPrograms(ProgramSchedule.weekStartOf(screen.date))
                        .map { marked -> weekly.all { it.id in marked } }
                }
            }

    /**
     * Each followed sequence's place (ROADMAP N176).
     *
     * Read only while a sequence is followed, so a shelf of weekly programs costs home nothing. The
     * map is by program id, because the card names the program it belongs to and two blocks can run
     * at once (P3.12).
     */
    private val sequenceSchedules: Flow<Map<String, SequenceSchedule>> =
        activePrograms.flatMapLatest { programs ->
            val sequences = programs.filter { it.kind == ProgramKind.SEQUENCE }
            if (sequences.isEmpty()) {
                flowOf(emptyMap())
            } else {
                combine(
                    sequences.map { program ->
                        programRepository.observeSequenceSchedule(program.id)
                            .map { schedule -> program.id to schedule }
                    },
                ) { perProgram ->
                    perProgram.mapNotNull { (id, schedule) -> schedule?.let { id to it } }.toMap()
                }
            }
        }

    /** A followed block's cards, schedules and whether one of its sessions was trained today (N408). */
    private data class SequencePart(
        val plans: List<TodayPlan>,
        val schedules: Map<String, SequenceSchedule>,
        val doneToday: Boolean,
    )

    /** The program-shaped sources the plan surface reads, kept together so the combine below stays flat. */
    private data class ProgramsPart(
        val programs: List<WorkoutProgram>,
        val slots: List<ProgramSlot>,
        val deloadWeeks: List<DeloadWeek>,
        val isExemptWeek: Boolean,
        val sequencePlans: List<TodayPlan>,
        val schedules: Map<String, SequenceSchedule>,
        /** True when a followed block trained a session today (ROADMAP N408). */
        val sequenceDoneToday: Boolean = false,
        /** The week's oldest miss, or null when nothing was missed (ROADMAP N399). */
        val catchUp: CatchUpPlan? = null,
        /** Today's weekly occurrences a finished session already settled (ROADMAP N408). */
        val doneSlots: Set<String> = emptySet(),
    )

    /**
     * What makes [catchUp] re-read besides the day itself (ROADMAP N399).
     *
     * The read is not a live query — it is one suspended question — so nothing about a **write** would
     * refresh it: a skipped day left its card on the screen until the day rolled over, which is the one
     * thing *Skip* exists to prevent (N399). A counter rather than a boolean, so two refreshes in a row
     * are two reads rather than one conflated value.
     */
    private val catchUpRefresh = MutableStateFlow(0)

    /**
     * The week's oldest miss, read per screen day rather than on a ticker (ROADMAP N399).
     *
     * `pendingOccurrences` is the gate's own question, asked here so home can draw its answer: a suspended
     * read, so it re-asks when the day rolls over, when the screen resumes, and after a skip writes the
     * day off. **A failed read is no card**, the same way the gate proceeds on one — a schedule lookup must
     * not be able to take the screen's day away.
     */
    private val catchUp: Flow<CatchUpPlan?> =
        combine(screenDay, catchUpRefresh) { screen, _ -> screen }.flatMapLatest { screen ->
            flow {
                val result = programRepository.pendingOccurrences(screen.date, screen.zone)
                emit((result as? DataResult.Success)?.data?.let(::catchUpFor))
            }
        }

    /**
     * Today's weekly occurrences already settled by a finished session (ROADMAP N408).
     *
     * A suspended read refreshed with the screen day, like [catchUp], because what changes it is a session
     * finished while this screen was away. `occurrencesOn` is the adherence reading of the same occurrence
     * (P3.3, P3.13), so the card home leaves out and the day the calendar scores cannot disagree; the date is
     * passed as both the day asked about and today, so only today's own occurrences are read.
     */
    private val doneToday: Flow<Set<String>> =
        combine(screenDay, catchUpRefresh) { screen, _ -> screen }.flatMapLatest { screen ->
            flow {
                val result = adherenceRepository.occurrencesOn(
                    date = screen.date,
                    today = screen.date,
                    zone = screen.zone,
                )
                emit(
                    (result as? DataResult.Success)?.data
                        ?.filter { it.state == OccurrenceState.DONE }
                        ?.map { it.slotId }
                        ?.toSet()
                        .orEmpty(),
                )
            }
        }

    private val programsPart: Flow<ProgramsPart> =
        combine(
            combine(
                activePrograms,
                activeProgramSlots,
                deloadWeeks,
                exemptWeek,
                combine(activePrograms, sequenceSchedules, screenDay) { programs, schedules, screen ->
                    SequencePart(
                        plans = sequenceTodayPlans(programs, schedules, screen.date),
                        schedules = schedules,
                        doneToday = sequenceTrainedOn(programs, schedules, screen.date),
                    )
                },
            ) { programs, slots, deloads, exempt, sequences ->
                ProgramsPart(
                    programs = programs,
                    slots = slots,
                    deloadWeeks = deloads,
                    isExemptWeek = exempt,
                    sequencePlans = sequences.plans,
                    schedules = sequences.schedules,
                    sequenceDoneToday = sequences.doneToday,
                )
            },
            catchUp,
            doneToday,
        ) { part, missed, done -> part.copy(catchUp = missed, doneSlots = done) }

    val uiState: StateFlow<WorkoutsHomeUiState> = combine(
        activeWorkout,
        // Hidden workouts are offered here (ROADMAP N214): a substitute is what the lifter trains
        // today, not what a program is composed from, so hiding one must not take it out of the one
        // picker that can put a rarely used plan into a session.
        templateRepository.observeTemplates(includeHidden = true),
        programsPart,
        measurementRepository.observeAll(),
        screenDay,
    ) { workout, templates, programs, measurements, screen ->
        val weekday = screen.date.dayOfWeek
        val today = todayPlanView(
            planned = todaysPlanFor(
                programs = programs.programs,
                slots = programs.slots,
                deloadWeeks = programs.deloadWeeks,
                date = screen.date,
                zone = screen.zone,
            ) + programs.sequencePlans,
            doneSlotIds = programs.doneSlots,
            sequenceTrained = programs.sequenceDoneToday,
        )
        WorkoutsHomeUiState(
            isLoading = false,
            activeWorkout = workout,
            today = weekday,
            // N114: the day the row is about is this screen's own captured one, not a live reading.
            todayIsMeasured = measurements.any { it.isDailyOn(screen.date, screen.zone) },
            todaysPlan = today.plans,
            todayDone = today.isDone,
            nextSession = earlierOf(
                nextWeeklySession(
                    programs.programs,
                    programs.slots,
                    screen.date,
                    programs.deloadWeeks,
                    screen.zone,
                ),
                nextSequenceSession(programs.programs, programs.schedules),
            ),
            // N126: what makes an empty day a rest day rather than a day with nothing to say.
            hasActiveProgram = programs.programs.isNotEmpty(),
            catchUp = programs.catchUp,
            isExemptWeek = programs.isExemptWeek,
            finishedBlocks = finishedBlockNames(programs.programs, programs.schedules),
            templates = templates,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = WorkoutsHomeUiState(),
    )

    /**
     * Ticks once a second, and **only while a workout is running**: an idle home
     * screen should not hold a timer open for a button that says "Start workout".
     */
    val clock: StateFlow<WorkoutClock> = activeSession
        .flatMapLatest { session ->
            if (session == null) {
                flowOf(WorkoutClock())
            } else {
                ticker.map { WorkoutClock(elapsed = elapsedSince(session)) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = WorkoutClock(),
        )

    private fun elapsedSince(session: WorkoutSession): String =
        WorkoutFormat.elapsed(Duration.between(session.startedAt, timeSource.now()))

    /**
     * Records that one occurrence is trained with a different workout, or clears it (ROADMAP P3.11).
     *
     * The week is the one [screenDay] falls in — the day the tapped row was drawn for — so the
     * write is keyed to the occurrence on screen rather than to whatever day the clock has reached
     * since. [templateId] null restores the slot's own workout.
     */
    /**
     * Records that the block's next session was skipped, dated the day it was skipped (B195).
     *
     * A block's session happens once, so this is the only way past one that cannot be trained — the
     * week-keyed *Continue* is the weekly program's answer and means nothing to a sequence.
     */
    /**
     * Re-reads the device day after a resume, and with it what is still owed (N286, N399).
     *
     * The day is a no-op until the date actually changes, as it always was; the schedule is re-read
     * either way, because a session finished or a program edited while this screen was away is exactly
     * what a catch-up card is about — and a card that outlived its own workout would be the nag the
     * feature exists not to be.
     */
    fun onResume() {
        screenDay.update {
            val zone = zoneSource.zone()
            ScreenDay(timeSource.now().atZone(zone).toLocalDate(), zone)
        }
        catchUpRefresh.update { reads -> reads + 1 }
    }

    suspend fun skipBlockSession(slotId: String): DataResult<Unit> =
        programRepository.skipBlockSession(slotId, screenDay.value.date)

    /**
     * Records that a missed occurrence was passed over, which is what takes its catch-up card away
     * (ROADMAP N399).
     *
     * The same write the gate's *Continue* makes for a whole week, for the one day the card offered. The week
     * is the one [screenDay] falls in — the day the card was drawn for — so a card pressed just after
     * midnight still settles the week it named. A landed skip re-reads the week at once: the card must go
     * when the answer is given, not at the next resume (N399).
     */
    suspend fun skipOccurrence(slotId: String): DataResult<Unit> =
        programRepository.skipOccurrences(slotIds = listOf(slotId), weekStart = weekStart)
            .also { skipped -> if (skipped is DataResult.Success) catchUpRefresh.update { it + 1 } }

    suspend fun setSubstitution(slotId: String, templateId: String?): DataResult<Unit> =
        programRepository.setSubstitution(
            slotId = slotId,
            weekStart = weekStart,
            templateId = templateId,
        )

    private val ticker: Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(TICK_MILLIS)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val TICK_MILLIS = 1_000L
    }
}

/**
 * The followed blocks that are over, by name (ROADMAP B197).
 *
 * Pure and file-level so the sentence has something a test can hold: a block whose schedule has no
 * next session is finished, and the screen says so instead of calling the day a rest.
 */
internal fun finishedBlockNames(
    programs: List<WorkoutProgram>,
    schedules: Map<String, SequenceSchedule>,
): List<String> = programs.filter { schedules[it.id]?.isComplete == true }.map { it.name }

/**
 * True when a followed block trained a session on [date] (ROADMAP N408).
 *
 * A block's card advances as soon as its session is matched, so it is gone by the next read; its
 * schedule's [SequenceSchedule.lastSession] still says the day was trained. A skipped session moves the
 * schedule but is not training, and is not counted.
 */
internal fun sequenceTrainedOn(
    programs: List<WorkoutProgram>,
    schedules: Map<String, SequenceSchedule>,
    date: LocalDate,
): Boolean = programs.any { program ->
    program.kind == ProgramKind.SEQUENCE && schedules[program.id]?.lastSession == date
}

/**
 * A sequence's cards for today: its next session when it is due or overdue (ROADMAP N176).
 *
 * One card per followed block, and nothing before the start date or on a day the next session is not
 * due yet — home says rest and names the day it is due (N177). Pure and file-level like
 * [todaysPlanFor], so the rule is testable without a database.
 */
internal fun sequenceTodayPlans(
    programs: List<WorkoutProgram>,
    schedules: Map<String, SequenceSchedule>,
    today: LocalDate,
): List<TodayPlan> = programs.mapNotNull { program ->
    val schedule = schedules[program.id] ?: return@mapNotNull null
    val next = schedule.next ?: return@mapNotNull null
    if (!schedule.isDue) return@mapNotNull null
    TodayPlan(
        id = next.id,
        templateId = next.templateId,
        name = next.templateName,
        exerciseCount = next.exerciseCount,
        slotId = next.id,
        programName = program.name,
        isSequence = true,
        sequencePosition = schedule.position,
        sequenceLength = schedule.length,
        dueDate = schedule.due,
        isOverdue = schedule.due?.isBefore(today) == true,
    )
}

/**
 * What is scheduled for [date] (ROADMAP P3.3, unioned by P3.12).
 *
 * The union of the active programs' slots, even on a day they schedule nothing — an empty day is
 * rest, not a fallback. The N16 weekday pins were the other branch of this and went with the column
 * they read (ROADMAP N56): with no active program there is then no *Today* list, which is the change
 * stating that a day is a scheduling fact and scheduling is what a program is for.
 *
 * **Only a weekly program's slots are a day's plan** (B194): a block's weekday places one session
 * rather than scheduling a recurring one, and its card is [sequenceTodayPlans]' own.
 *
 * **A phased weekly program contributes the week [date] falls in** (N292), through the same
 * derivation adherence and the run read, so no screen can disagree about which authored week is
 * current. A program without phases contributes every slot, exactly as before.
 *
 * File-level and pure so the union can be tested without a database or a ViewModel.
 */
internal fun todaysPlanFor(
    programs: List<WorkoutProgram>,
    slots: List<ProgramSlot>,
    date: LocalDate,
    deloadWeeks: List<DeloadWeek> = emptyList(),
    zone: ZoneId = ZoneId.systemDefault(),
): List<TodayPlan> =
    // No active program, no dated plan (ROADMAP N56). An orphaned slot — a program that was
    // deactivated after its slots were written — is not a schedule either: the slots belong to the
    // program that follows them.
    if (programs.isEmpty()) {
        emptyList()
    } else {
        val plans = deloadWeeks.associateBy { it.programId }
        programs.filter { it.kind == ProgramKind.WEEKLY }.flatMap { program ->
            // A built plan replaces the whole week it was made for (ROADMAP N147): the days it kept
            // are the week's days, and the slots it did not keep offer nothing that day. A week marked
            // with no plan has no entry, which is P3.10's shape and keeps the slots.
            val plan = plans[program.id]?.takeIf { it.days.isNotEmpty() }
            if (plan != null) {
                plan.days.filter { it.weekday == date.dayOfWeek }.sortedBy { it.position }.map { day ->
                    TodayPlan(
                        id = day.id,
                        templateId = day.templateId,
                        name = day.templateName,
                        exerciseCount = day.exerciseCount,
                        slotId = null,
                        programName = program.name,
                        isDeload = true,
                    )
                }
            } else {
                // The current phase week's slots (N292), then this day's among them.
                ProgramPhases.currentSlots(program, slots, date, zone)
                    .filter { it.programId == program.id && it.weekday == date.dayOfWeek }
                    .sortedBy { it.position }
                    .map { slot ->
                        TodayPlan(
                            id = slot.id,
                            templateId = slot.templateId,
                            name = slot.templateName,
                            exerciseCount = slot.exerciseCount,
                            slotId = slot.id,
                            // Named for the preview's subtitle (N127): a day can carry slots from more
                            // than one program (P3.12), and two cards may name the same workout.
                            programName = program.name,
                        )
                    }
            }
        }
    }

/** Today's plan after the occurrences a finished session settled are left out, and whether the day is done. */
internal data class TodayPlanView(
    /** What is still to do today, in the schedule's order. */
    val plans: List<TodayPlan>,
    /** True when the day had a plan and none of it is left — the training is done, not that the day is empty. */
    val isDone: Boolean,
)

/**
 * Today's plan once the occurrences a finished session already settled are taken away (ROADMAP N408).
 *
 * [planned] is the day's schedule as [todaysPlanFor] and [sequenceTodayPlans] state it, and [doneSlotIds]
 * the weekly occurrences adherence already counts as done — the same reading the calendar scores, so home
 * and the record cannot disagree about whether today was trained. A **built deload day** is not a weekly
 * occurrence and is left alone; a **block's session** advances itself, and [sequenceTrained] says when one
 * was trained today so the empty day still closes. A day with nothing scheduled and no block trained is
 * not "done".
 *
 * Pure, so the rule is tested without a database or a screen.
 */
internal fun todayPlanView(
    planned: List<TodayPlan>,
    doneSlotIds: Set<String>,
    sequenceTrained: Boolean = false,
): TodayPlanView {
    val remaining = planned.filterNot { plan ->
        val slot = plan.slotId
        !plan.isSequence && !plan.isDeload && slot != null && slot in doneSlotIds
    }
    return TodayPlanView(
        plans = remaining,
        isDone = remaining.isEmpty() && (planned.isNotEmpty() || sequenceTrained),
    )
}

/**
 * The week's oldest miss, as the card that offers it, or null when nothing was missed (ROADMAP N399).
 *
 * `pendingOccurrences` already answers the question — this week's scheduled days with neither a session nor
 * a recorded skip, oldest first, with blocks and exempt weeks left out (B163, B195) — so the card is its
 * head and [CatchUpPlan.remaining] is the rest. **The oldest**, because that is the order the program itself
 * wrote and the occurrence the start gate's *Do it now* picks; a tie on one day keeps the programs' own
 * order. Pure, so the choice is tested without a database or a screen.
 */
internal fun catchUpFor(occurrences: List<PendingOccurrence>): CatchUpPlan? {
    val first = occurrences.minByOrNull { it.date } ?: return null
    return CatchUpPlan(
        plan = TodayPlan(
            // The slot's own id, so the card's preview and start read the occurrence it belongs to (N73).
            id = first.slotId,
            templateId = first.templateId,
            name = first.templateName,
            exerciseCount = first.exerciseCount,
            slotId = first.slotId,
            programName = first.programName.takeIf { it.isNotEmpty() },
            missedOn = first.date,
        ),
        remaining = occurrences.size - 1,
    )
}
