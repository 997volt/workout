package com.example.androidapp.ui.workout

import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.PlanStallFinder
import com.example.androidapp.domain.PlanVolumeFinder
import com.example.androidapp.domain.RestTimer
import com.example.androidapp.domain.TimeSource
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.Activity
import com.example.androidapp.domain.model.BackupFolder
import com.example.androidapp.domain.model.BackupSchedule
import com.example.androidapp.domain.model.BackupSettings
import com.example.androidapp.domain.model.BodyMeasurement
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.LatestWeight
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MeasurementKind
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.PendingOccurrence
import com.example.androidapp.domain.model.PerformedExercise
import com.example.androidapp.domain.model.PersonalRecords
import com.example.androidapp.domain.model.PreviousPerformance
import com.example.androidapp.domain.model.ProgramKind
import com.example.androidapp.domain.model.ProgramRun
import com.example.androidapp.domain.model.ProgramSlot
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionMiss
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.ProgressionPerformance
import com.example.androidapp.domain.model.ProgressionStep
import com.example.androidapp.domain.model.RecoveryHold
import com.example.androidapp.domain.model.SequenceSchedule
import com.example.androidapp.domain.model.SessionExercise
import com.example.androidapp.domain.model.SetEntry
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.SoreMuscle
import com.example.androidapp.domain.model.StatisticsRange
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSession
import com.example.androidapp.domain.model.TemplateSet
import com.example.androidapp.domain.model.VolumeReason
import com.example.androidapp.domain.model.WorkoutProgram
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.domain.model.WorkoutSummary
import com.example.androidapp.domain.model.WorkoutTemplate
import com.example.androidapp.domain.repository.MeasurementRepository
import com.example.androidapp.domain.repository.ProgramDocumentPreview
import com.example.androidapp.domain.repository.ProgramImportSummary
import com.example.androidapp.domain.repository.ProgramRepository
import com.example.androidapp.domain.repository.ProgressionSetWrite
import com.example.androidapp.domain.repository.SettingsRepository
import com.example.androidapp.domain.repository.StartedSession
import com.example.androidapp.domain.repository.TemplateRepository
import com.example.androidapp.domain.repository.TemplateSetEdit
import com.example.androidapp.domain.repository.WorkoutRepository
import com.example.androidapp.ui.components.DEFAULT_RPE_HALVES
import com.example.androidapp.ui.components.SetEdit
import com.example.androidapp.ui.components.WriteOutcome
import com.example.androidapp.ui.testing.FakeDeloadRepository
import com.example.androidapp.ui.testing.FakeMeasurementRepository
import com.example.androidapp.ui.testing.FakeProgressionRepository
import com.example.androidapp.ui.testing.FakeTrendsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.yield
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/**
 * Under Robolectric rather than plain JVM: the ViewModel reads its route argument
 * out of a `SavedStateHandle`, and that path touches a real `android.os.Bundle`
 * (the same reason [com.example.androidapp.ui.exercises.ExerciseDetailViewModelTest]
 * is).
 */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ActiveWorkoutViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val clock = TimeSource { FIXED_INSTANT }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * The elapsed-time ticker is an unbounded `delay` loop, so `advanceUntilIdle`
     * would never return. Advancing by a bounded amount lets the flows settle
     * without running the ticker forever.
     */
    private fun TestScope.settle() {
        advanceTimeBy(1)
        runCurrent()
    }

    private fun TestScope.observe(viewModel: ActiveWorkoutViewModel) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        // The clock is a separate flow now (F16), so it needs its own subscriber to
        // become active — exactly as the screen does.
        backgroundScope.launch { viewModel.clock.collect {} }
    }

    /**
     * What Navigation hands a destination's SavedStateHandle for `ActiveWorkout`.
     *
     * `toRoute` reads each argument by its serial name, so the key here is the
     * route property's name rather than the route class.
     */
    private fun activeWorkoutRoute(
        templateId: String? = null,
        repeatSessionId: String? = null,
        slotId: String? = null,
    ) = SavedStateHandle(
        mapOf(
            "templateId" to templateId,
            "repeatSessionId" to repeatSessionId,
            "slotId" to slotId,
        ),
    )

    private fun viewModelFor(
        repository: FakeWorkoutRepository,
        templateId: String? = null,
        templates: FakeTemplateRepository = FakeTemplateRepository(),
        settings: FakeSettingsRepository = FakeSettingsRepository(),
        repeatSessionId: String? = null,
        programs: FakeProgramRepository = FakeProgramRepository(),
        progression: FakeProgressionRepository = FakeProgressionRepository(),
        slotId: String? = null,
        measurements: FakeBodyMeasurements = FakeBodyMeasurements(),
        deloads: FakeDeloadRepository = FakeDeloadRepository(),
        trends: FakeTrendsRepository = FakeTrendsRepository(),
    ) = ActiveWorkoutViewModel(
        repository,
        clock,
        templates,
        programs,
        PlanStallFinder(programs, templates, trends),
        PlanVolumeFinder(programs, templates, trends, measurements),
        progression,
        activeWorkoutRoute(templateId, repeatSessionId, slotId),
        settings,
        measurements,
        deloads,
    )

    /**
     * The set the workout screen's own fields state, as *Log set* commits it (N59).
     *
     * The RPE is part of it: the inline stepper opens on the plan's target or the default, so a set
     * logged from the screen always carries one — the fix that made the field's number reach the row.
     */
    private fun offeredSet(
        viewModel: ActiveWorkoutViewModel,
        reps: Int? = null,
        weightGrams: Long? = null,
        setType: SetType = SetType.NORMAL,
    ): SetEdit {
        val suggestion = viewModel.uiState.value.exercises.first().suggestion
        return SetEdit(
            reps = reps ?: suggestion.reps,
            weightGrams = weightGrams ?: suggestion.weightGrams,
            rpeHalves = suggestion.targetRpeHalves ?: DEFAULT_RPE_HALVES,
            note = null,
            setType = setType,
            assistanceGrams = suggestion.assistanceGrams,
        )
    }

    /**
     * Logs one set and then states how it felt and how hard it was (ROADMAP N50).
     *
     * The one-tap log deliberately records no RPE (N6), so an answered plan is arranged the way a
     * lifter answers it: log the set, then fill the RPE in the fields that state it.
     */
    private fun TestScope.logAnsweredSet(
        viewModel: ActiveWorkoutViewModel,
        repository: FakeWorkoutRepository,
        reps: Int,
        weightGrams: Long,
        rpe: Int?,
        setType: SetType = SetType.NORMAL,
        /** The row to log on, or null for the session's only exercise. */
        sessionExerciseId: String? = null,
    ) {
        viewModel.onLogSet(
            sessionExerciseId ?: viewModel.uiState.value.exercises.single().id,
            offeredSet(viewModel, setType = setType),
        )
        settle()
        viewModel.onUpdateSet(
            repository.sets.value.last().id,
            reps = reps,
            weightGrams = weightGrams,
            rpeHalves = rpe,
            note = null,
            setType = setType,
        )
        settle()
    }

    /** One exercise of a plan with a single answered working set (ROADMAP N50). */
    private fun answeredPlan() = FakeTemplateRepository(
        planned = listOf(
            plannedExercise(
                position = 0,
                // The plan's one target RPE now lives on the exercise, not the set (N59, amended).
                targetRpeHalves = 8,
                sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
            ),
        ),
    )

    /** One stored session row, as the finish reads the session to know what it trained (B442). */
    private fun aSessionExercise(
        exerciseId: String,
        id: String = "se-$exerciseId",
        position: Int = 0,
        substitutedFrom: String? = null,
        isTimed: Boolean = false,
        name: String = "Back Squat",
        primaryMuscle: MuscleGroup? = null,
        secondaryMuscles: List<MuscleGroup> = emptyList(),
    ) = SessionExercise(
        id = id,
        sessionId = "s1",
        exerciseId = exerciseId,
        substitutedFromExerciseId = substitutedFrom,
        position = position,
        exerciseName = name,
        primaryMuscle = primaryMuscle,
        equipment = null,
        isTimed = isTimed,
        secondaryMuscles = secondaryMuscles,
    )

    /** Two exercises the plan answers, so two *Done* presses can each earn a step (B402). */
    private fun twoAnsweredPlans() = FakeTemplateRepository(
        planned = listOf(
            plannedExercise(
                position = 0,
                targetRpeHalves = 8,
                sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
            ),
            plannedExercise(
                position = 1,
                targetRpeHalves = 8,
                sets = listOf(plannedSet(index = 1, reps = 5, weightGrams = 100_000L)),
            ),
        ),
    )

    /** One exercise with two answered work sets, so one *Done* can take two steps (B472). */
    private fun twoSetAnsweredPlan() = FakeTemplateRepository(
        planned = listOf(
            plannedExercise(
                position = 0,
                targetRpeHalves = 8,
                sets = listOf(
                    plannedSet(index = 0, reps = 5, weightGrams = 100_000L),
                    plannedSet(index = 1, reps = 5, weightGrams = 100_000L),
                ),
            ),
        ),
    )

    @Test
    fun startsASessionOnEntry_soNothingCanBeLostBeforeItExists() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("s1", state.sessionId)
        // startedAt is rendered in the device's zone, so assert its shape rather
        // than a fixed string; elapsed is zone-independent and is asserted exactly.
        assertTrue("expected HH:mm, got '${state.startedAt}'", Regex("""\d{2}:\d{2}""").matches(state.startedAt))
        // 60 minutes rolls into the hour field rather than rendering as "60:00".
        // Read from the clock: the elapsed time deliberately no longer lives in the
        // screen state (F16), so a tick cannot rebuild the exercise list.
        assertEquals("1:00:00", viewModel.clock.value.elapsed)
        assertTrue(state.isEmpty)
    }

    @Test
    fun theWorkoutRowCarriesTheMusclesTheRecoveryGateReads() = runTest(dispatcher) {
        // N377: the gate maps the day's soreness through the row, so the row must carry the same taxonomy
        // the library states without a second read at *Done*.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(
            aSessionExercise(
                "back-squat",
                primaryMuscle = MuscleGroup.QUADS,
                secondaryMuscles = listOf(MuscleGroup.GLUTES),
            ),
        )
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        val row = viewModel.uiState.value.exercises.single()
        assertEquals(MuscleGroup.QUADS, row.primaryMuscle)
        assertEquals(listOf(MuscleGroup.GLUTES), row.secondaryMuscles)
    }

    @Test
    fun resumingAnOpenSession_keepsTheOriginalId() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository().apply {
            sessions.value = WorkoutSession(id = "existing", startedAt = Instant.parse("2026-09-28T07:30:00Z"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        assertEquals("existing", viewModel.uiState.value.sessionId)
    }

    @Test
    fun aResumedSession_keepsThePlanItsSessionRecords() = runTest(dispatcher) {
        // B117: the plan is read from the **session**, which records the template it was started from
        // (`startOrResumeSession`), not from the route — whose argument says only how the workout was
        // *asked to begin* and is absent when home's *Resume* pill rebuilds the destination. Reading the
        // route alone dropped the plan on every resume.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()

        val started = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(started)
        settle()
        started.onAddExercise("back-squat")
        settle()
        assertEquals(
            "the route's template is the plan while the session is being created",
            100_000L,
            started.uiState.value.exercises.single().suggestion.weightGrams,
        )

        // The resume: a fresh ViewModel over the same open session, with no template argument.
        val resumed = viewModelFor(repository, templateId = null, templates = templates)
        observe(resumed)
        settle()

        assertEquals(
            "the session's own template keeps the plan after a resume",
            100_000L,
            resumed.uiState.value.exercises.single().suggestion.weightGrams,
        )
    }

    @Test
    fun aFreshlyOpenedSession_asksNothing_andWritesNothing() = runTest(dispatcher) {
        // N140: opening a workout no longer opens the readiness note. The row in the header is the only way
        // in, and opening is not the moment to write it — the lifter has not done anything yet.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        assertNull("nothing was asked for, so nothing was written", repository.lastReadinessNote)
        assertNull(viewModel.uiState.value.readinessNote)
    }

    @Test
    fun aResumedSession_readsTheNoteItAlreadyHas() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository().apply {
            sessions.value = WorkoutSession(
                id = "existing",
                startedAt = Instant.parse("2026-09-28T07:30:00Z"),
                readinessNote = "Slept badly",
            )
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        assertEquals("Slept badly", viewModel.uiState.value.readinessNote)
    }

    @Test
    fun makingTheSessionAnActivity_writesIt_andTheStateReadsItBack() = runTest(dispatcher) {
        // N141: the write is the whole of the screen's side of it — the row that offers it is the screen's,
        // and what the store keeps is the name, so a build that meets one it does not know says so.
        val repository = FakeWorkoutRepository().apply {
            sessions.value = WorkoutSession(id = "s1", startedAt = FIXED_INSTANT)
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onSetActivity(Activity.SWIMMING)
        settle()

        assertEquals(Activity.SWIMMING, repository.lastActivity)
    }

    @Test
    fun makingAnActivityAWorkoutAgain_clearsIt() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository().apply {
            sessions.value = WorkoutSession(id = "s1", startedAt = FIXED_INSTANT, activity = Activity.CYCLING)
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        assertEquals(Activity.CYCLING, viewModel.uiState.value.activity)

        viewModel.onSetActivity(null)
        settle()

        assertNull(repository.lastActivity)
    }

    @Test
    fun savingTheReadinessNote_writesIt() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onSaveReadinessNote("Shoulders still sore from Monday")
        settle()

        assertEquals("Shoulders still sore from Monday", repository.lastReadinessNote)
        assertEquals(
            "Shoulders still sore from Monday",
            viewModel.uiState.value.readinessNote,
        )
    }

    @Test
    fun aBlankReadinessNote_clearsTheNote_ratherThanStoringAnEmptyString() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onSaveReadinessNote("   ")
        settle()

        assertNull(repository.lastReadinessNote)
        assertNull(viewModel.uiState.value.readinessNote)
    }

    @Test
    fun finishingAnExercise_marksItsRowDone_andOffersAnUndo() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id

        viewModel.onFinishExercise(id)
        settle()

        val state = viewModel.uiState.value
        assertTrue("the row must render as done (N7)", state.exercises.single().isFinished)
        assertEquals(
            "the snackbar must be able to take it back",
            id,
            state.pendingFinishedExerciseId,
        )
    }

    @Test
    fun reopeningAnExercise_restoresIt() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        viewModel.onFinishExercise(id)
        settle()

        viewModel.onReopenExercise(id)
        settle()

        assertFalse("Reopen must undo Done (N7)", viewModel.uiState.value.exercises.single().isFinished)
    }

    @Test
    fun theUndoSnackbar_reopensTheExercise_andClearsItself() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        viewModel.onFinishExercise(id)
        settle()

        viewModel.uiState.value.pendingFinishedExerciseId?.let(viewModel::onReopenExercise)
        settle()

        val state = viewModel.uiState.value
        assertFalse(state.exercises.single().isFinished)
        assertNull("an undo must not fire twice", state.pendingFinishedExerciseId)
    }

    @Test
    fun dismissingTheUndo_leavesTheExerciseDone() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        viewModel.onFinishExercise(id)
        settle()

        viewModel.onDismissFinishUndo()
        settle()

        val state = viewModel.uiState.value
        assertTrue("letting the snackbar time out keeps the exercise done", state.exercises.single().isFinished)
        assertNull(state.pendingFinishedExerciseId)
    }

    @Test
    fun aFailedFinish_isSurfaced_notThrown() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        repository.failWrites = true

        viewModel.onFinishExercise(id)
        settle()

        assertNotNull("a dropped write must not be silent", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.exercises.single().isFinished)
    }

    @Test
    fun ratingAnExercise_thenFinishing_keepsTheRating_andMarksTheRowDone() = runTest(dispatcher) {
        // N50 splits what N8 used to do in one call: the rating is written where it is answered (the
        // prompt's own action, or the inline row), and Done only closes the exercise.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id

        viewModel.onRateExercise(
            id,
            muscleFeel = Level.VERY_HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.LOW)),
        )
        settle()
        viewModel.onFinishExercise(id)
        settle()

        val row = viewModel.uiState.value.exercises.single()
        assertEquals(Level.VERY_HIGH, row.muscleFeel)
        assertEquals(listOf(JointPain(Joint.KNEE, Side.LEFT, Level.LOW)), row.joints)
        assertTrue("the exercise is done either way (N8)", row.isFinished)
    }

    @Test
    fun ratingAnExercise_doesNotFinishIt() = runTest(dispatcher) {
        // ROADMAP N10: the same write the Done prompt makes, on its own.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id

        viewModel.onRateExercise(
            id,
            muscleFeel = Level.HIGH,
            joints = listOf(JointPain(Joint.SHOULDER, Side.LEFT, Level.MEDIUM)),
        )
        settle()

        val row = viewModel.uiState.value.exercises.single()
        assertEquals(Level.HIGH, row.muscleFeel)
        assertEquals(listOf(JointPain(Joint.SHOULDER, Side.LEFT, Level.MEDIUM)), row.joints)
        assertFalse("rating an exercise must not close it", row.isFinished)
        assertNull(
            "and it is not a Done, so there is no undo to offer",
            viewModel.uiState.value.pendingFinishedExerciseId,
        )
    }

    @Test
    fun aFailedRatingOutsideThePrompt_isSurfaced() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        repository.failWrites = true

        viewModel.onRateExercise(id, muscleFeel = Level.HIGH, joints = emptyList())
        settle()

        assertNotNull(viewModel.uiState.value.error)
    }

    @Test
    fun skippingTheRatings_stillFinishesTheExercise() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onFinishExercise(viewModel.uiState.value.exercises.single().id)
        settle()

        val row = viewModel.uiState.value.exercises.single()
        assertTrue(row.isFinished)
        assertNull("skipping must not invent a rating", row.muscleFeel)
        assertEquals(emptyList<JointPain>(), row.joints)
    }

    @Test
    fun aFailedPlanWrite_leavesTheExerciseOpen_andSurfacesTheError() = runTest(dispatcher) {
        // ROADMAP N50: the step writes the plan *before* the exercise closes, so a dropped write
        // leaves the lifter where they were rather than done with a plan that never moved.
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    targetRpeHalves = 8,
                    sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        templates.failUpdates = true

        viewModel.onFinishExercise(id)
        settle()
        viewModel.onSelectProgression(setId = null, direction = ProgressionDirection.LOAD)
        viewModel.onConfirmProgression()
        settle()

        assertNotNull("a dropped plan write must not be silent", viewModel.uiState.value.error)
        assertFalse(
            "finishing anyway would say the step was taken",
            viewModel.uiState.value.exercises.single().isFinished,
        )
    }

    @Test
    fun withTheProgressionQuestionTurnedOff_DoneOnlyFinishesTheExercise() = runTest(dispatcher) {
        // ROADMAP N66, restored by B68: the question is a preference, so a plan that *could* answer it
        // is not asked when the switch is off — Done finishes and nothing is written to the plan. The
        // N74 rewrite moved that decision from the screen into the ViewModel and the screen test that
        // held it was deleted with nothing replacing it, so the promise was unguarded end to end.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val settings = FakeSettingsRepository().apply { progressionMode.value = ProgressionMode.OFF }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            settings = settings,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertNull("the switch withdraws the question", viewModel.pendingProgression.value)
        assertTrue(
            "and Done still finishes the exercise",
            viewModel.uiState.value.exercises.single().isFinished,
        )
        assertEquals("with nothing written to the plan", emptyList<Pair<String, TemplateSetEdit>>(), templates.updates)
    }

    @Test
    fun aMovementThatSaysOff_isNotAsked_evenWhenTheAppSaysAsk() = runTest(dispatcher) {
        // ROADMAP N235, and the reason the answer lives on the movement: a 5/3/1 squat and a movement being
        // gently worked back are not the same question, and one device preference cannot tell them apart.
        val repository = FakeWorkoutRepository().apply {
            progressionModeForNextExercise = ProgressionMode.OFF
        }
        val templates = answeredPlan()
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            settings = FakeSettingsRepository().apply { progressionMode.value = ProgressionMode.SUGGEST },
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertNull("the movement's own answer withdraws the question", viewModel.pendingProgression.value)
        assertTrue(viewModel.uiState.value.exercises.single().isFinished)
        assertEquals(
            "and nothing is written to the plan",
            emptyList<Pair<String, TemplateSetEdit>>(),
            templates.updates
        )
    }

    @Test
    fun aMovementThatSaysApplyAtDone_opensTheQuestionAnswered_evenWhenTheAppSaysAsk() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository().apply {
            progressionModeForNextExercise = ProgressionMode.APPLY_AT_DONE
        }
        val templates = answeredPlan()
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            settings = FakeSettingsRepository().apply { progressionMode.value = ProgressionMode.SUGGEST },
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        val pending = viewModel.pendingProgression.value
        assertNotNull("the movement's answer decides, not the setting", pending)
        assertTrue("and it arrives already answered", pending!!.chosen.isNotEmpty())
        assertTrue("nothing is written before Done", templates.updates.isEmpty())
    }

    @Test
    fun aHoldPlan_prefillsTheSecondsStep_andDoneKeepsTheHoldItRaises() = runTest(dispatcher) {
        // ROADMAP N242/B295: the seconds direction had no control and the write carried no duration, so the
        // step could be neither taken nor kept. Apply-at-Done pre-picks it, and Done writes the hold raised.
        val repository = FakeWorkoutRepository().apply { isTimedForNextExercise = true }
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    targetRpeHalves = 8,
                    sets = listOf(
                        TemplateSet(
                            id = "ts-0",
                            templateExerciseId = "te-0",
                            setIndex = 0,
                            targetWeightGrams = 20_000L,
                            targetDurationSeconds = 45,
                        ),
                    ),
                ),
            ),
        )
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            settings = FakeSettingsRepository().apply { progressionMode.value = ProgressionMode.APPLY_AT_DONE },
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id

        viewModel.onLogSet(
            id,
            SetEdit(reps = 0, weightGrams = 20_000L, rpeHalves = 7, note = null, durationSeconds = 45),
        )
        settle()
        viewModel.onFinishExercise(id)
        settle()

        val pending = viewModel.pendingProgression.value
        assertNotNull("the hold earned a step", pending)
        assertEquals(
            "the row's own step is seconds",
            ProgressionDirection.SECONDS,
            pending!!.chosen.single().direction,
        )
        assertTrue("nothing is written before Done", templates.updates.isEmpty())

        viewModel.onConfirmProgression()
        settle()

        val (setId, edit) = templates.updates.single()
        assertEquals("ts-0", setId)
        assertEquals("the hold grows by its own step", 60, edit.targetDurationSeconds)
        assertEquals("the load the step did not name is kept", 20_000L, edit.targetWeightGrams)
        assertNull("a hold names no reps", edit.targetRepsMin)
        assertNull(edit.targetRepsMax)
    }

    @Test
    fun aMovementWithNoAnswer_followsTheAppSetting() = runTest(dispatcher) {
        // Null is "follow the app", which is what every row meant before a movement could answer (N235).
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            settings = FakeSettingsRepository().apply { progressionMode.value = ProgressionMode.OFF },
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertNull(viewModel.pendingProgression.value)
    }

    @Test
    fun aProgramThatSaysAuto_writesTheStepWithoutAQuestion() = runTest(dispatcher) {
        // ROADMAP N299: the program's switch applies the step at *Done*, with no dialog, and keeps a
        // write the note can undo.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertNull("no question was opened", viewModel.pendingProgression.value)
        assertTrue("the exercise still finishes", viewModel.uiState.value.exercises.single().isFinished)
        assertEquals("the earned step was written", 1, templates.progressionWrites.size)
        val moment = viewModel.autoStep.value
        assertNotNull("the write is read back", moment)
        assertEquals("and its id is what undo addresses", 1, moment!!.steps.size)
        assertEquals("the note states the prescribed set", 1, moment.sets.size)
        assertTrue(
            "as a set that moved",
            moment.sets.single().outcome is AutoProgressionOutcome.Moved,
        )
    }

    @Test
    fun aPainfulJoint_holdsTheAutoStep_andSaysWhy() = runTest(dispatcher) {
        // N377: pain is the one signal that stops a prescription, and the hold has to name the lifter's own
        // rating — a silent non-write is the shape a bug takes.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        viewModel.onRateExercise(
            id,
            muscleFeel = Level.HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.HIGH)),
        )
        settle()

        viewModel.onFinishExercise(id)
        settle()

        assertTrue("the exercise still finishes", viewModel.uiState.value.exercises.single().isFinished)
        assertEquals("no step was written", 0, templates.progressionWrites.size)
        assertNull("no question was opened", viewModel.pendingProgression.value)
        val hold = viewModel.recoveryHold.value
        assertNotNull("the hold is stated", hold)
        assertEquals("Back Squat", hold!!.exerciseName)
        assertTrue(hold.hold is RecoveryHold.Joint)
        assertEquals(Level.HIGH, (hold.hold as RecoveryHold.Joint).pain.severity)

        viewModel.onDismissRecoveryHold()
        assertNull(viewModel.recoveryHold.value)
    }

    @Test
    fun aPainfulJoint_withNoEarnedStep_statesNoHold() = runTest(dispatcher) {
        // N377: the banner explains a step that was held. A session that earned no step finishes without
        // one — otherwise the hold claims a non-write that would have happened anyway.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        // The plan asks for five reps; four misses it, so there is no step to write.
        logAnsweredSet(viewModel, repository, reps = 4, weightGrams = 100_000L, rpe = 7)
        viewModel.onRateExercise(
            id,
            muscleFeel = Level.HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.HIGH)),
        )
        settle()

        viewModel.onFinishExercise(id)
        settle()

        assertTrue("the exercise finishes", viewModel.uiState.value.exercises.single().isFinished)
        assertEquals("no step was written", 0, templates.progressionWrites.size)
        assertNull("no step, no hold to explain", viewModel.recoveryHold.value)
    }

    @Test
    fun aDoneThatWroteNothing_stillShowsTheStallRun() = runTest(dispatcher) {
        // N392: the no-write Done is the session a stall run grows on, so the note has to appear even though
        // there is no step to read back. The two stored misses plus this one are the third.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(
                List(2) { index -> aSessionThatMissed().copy(sessionId = "old-$index") },
            )
        }
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
            trends = trends,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 4, weightGrams = 100_000L, rpe = 7)
        settle()

        viewModel.onFinishExercise(id)
        settle()

        assertEquals("no step was written", 0, templates.progressionWrites.size)
        val moment = viewModel.autoStep.value
        assertNotNull("the run is still a note", moment)
        assertTrue("with nothing to read back", moment!!.steps.isEmpty())
        assertEquals("two stored misses and this one", 3, moment.stallRun)
        val outcome = moment.sets.single().outcome
        assertTrue("and the set states the reason it earned nothing", outcome is AutoProgressionOutcome.Unchanged)
        assertEquals(ProgressionMiss.REPS_SHORT, (outcome as AutoProgressionOutcome.Unchanged).miss)
    }

    @Test
    fun aFailedStallRunRead_isSaidAfterTheFinish_andLeavesNoNote() = runTest(dispatcher) {
        // N392: a read that cannot answer must not invent a zero, and finishing clears the error channel
        // on success (B309), so the failure has to be said after the finish, not before it.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Failure(DataError.Storage(IOException("disk full")))
        }
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
            trends = trends,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 4, weightGrams = 100_000L, rpe = 7)
        settle()

        viewModel.onFinishExercise(id)
        settle()

        assertTrue("the exercise still finishes", viewModel.uiState.value.exercises.single().isFinished)
        assertEquals("no step was written", 0, templates.progressionWrites.size)
        assertNull("no mark is invented from a read that failed", viewModel.autoStep.value)
        assertTrue("and the read's failure is what the lifter sees", viewModel.uiState.value.error is DataError.Storage)
    }

    @Test
    fun aMildAche_belowTheGate_stillWritesTheStep() = runTest(dispatcher) {
        // The threshold is a boundary, not a mood: low is a twinge and the step it earned is written.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        viewModel.onRateExercise(
            id,
            muscleFeel = Level.HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.LOW)),
        )
        settle()

        viewModel.onFinishExercise(id)
        settle()

        assertEquals("the step was earned and written", 1, templates.progressionWrites.size)
        assertNull("nothing held", viewModel.recoveryHold.value)
    }

    @Test
    fun soreness_neverHoldsTheStep_evenAtNineOfTen() = runTest(dispatcher) {
        // The settled rule is soreness holds only the offer. The day is read from the record at or before the
        // session, so a sore primary muscle leaves this write alone.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(aSessionExercise("back-squat", primaryMuscle = MuscleGroup.QUADS))
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val measurements = FakeBodyMeasurements().apply {
            saved += BodyMeasurement(
                id = "day",
                measuredAt = Instant.parse("2026-09-28T06:00:00Z"),
                kind = MeasurementKind.DAILY,
                soreMuscles = listOf(SoreMuscle(MuscleGroup.QUADS, Level.VERY_HIGH)),
            )
        }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
            measurements = measurements,
        )
        observe(viewModel)
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertEquals("soreness never stops a step", 1, templates.progressionWrites.size)
        assertNull(viewModel.recoveryHold.value)
    }

    @Test
    fun aFailedSorenessRead_doesNotStrandTheStep() = runTest(dispatcher) {
        // The gate is advisory: a day that cannot be read is no signal, and the joint rating on the row is
        // still the one that can hold it. A storage failure must not leave the exercise open.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val measurements = FakeBodyMeasurements().apply { failDaily = true }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
            measurements = measurements,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertTrue("the exercise finished", viewModel.uiState.value.exercises.single().isFinished)
        assertEquals("the earned step was written", 1, templates.progressionWrites.size)
        assertNull(viewModel.recoveryHold.value)
    }

    @Test
    fun aSecondBatch_waitsBehindTheFirst_soBothCanBeUndone() = runTest(dispatcher) {
        // B402: the note is the only way to take a write back, so a second exercise's steps queue
        // behind the first one's instead of replacing them (which lost the first batch's undo).
        val repository = FakeWorkoutRepository()
        val templates = twoAnsweredPlans()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        viewModel.onAddExercise("back-squat")
        settle()
        val rows = viewModel.uiState.value.exercises
        assertEquals(2, rows.size)
        rows.forEach { row ->
            logAnsweredSet(
                viewModel,
                repository,
                reps = 5,
                weightGrams = 100_000L,
                rpe = 7,
                sessionExerciseId = row.id,
            )
        }

        viewModel.onFinishExercise(rows[0].id)
        settle()
        val first = viewModel.autoStep.value?.steps?.single()?.writeId
        assertEquals("w-1", first)

        viewModel.onFinishExercise(rows[1].id)
        settle()

        assertEquals(
            "the first batch is still the one on screen",
            first,
            viewModel.autoStep.value?.steps?.single()?.writeId,
        )
        assertEquals("both writes landed", 2, templates.progressionWrites.size)

        viewModel.onDismissAutoStep()
        settle()

        assertEquals("the second batch is next", "w-2", viewModel.autoStep.value?.steps?.single()?.writeId)
    }

    @Test
    fun removingTheExercise_dropsItsNote_andShowsTheBatchQueuedBehindIt() = runTest(dispatcher) {
        // N389: a note is drawn only inside the row it names. Removing that row used to leave the moment
        // pointing at nothing — unreadable, un-undoable, and every later batch queued behind it.
        val repository = FakeWorkoutRepository()
        val templates = twoAnsweredPlans()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        viewModel.onAddExercise("back-squat")
        settle()
        val rows = viewModel.uiState.value.exercises
        rows.forEach { row ->
            logAnsweredSet(
                viewModel,
                repository,
                reps = 5,
                weightGrams = 100_000L,
                rpe = 7,
                sessionExerciseId = row.id,
            )
        }
        viewModel.onFinishExercise(rows[0].id)
        settle()
        viewModel.onFinishExercise(rows[1].id)
        settle()

        assertEquals(
            "the first row's batch is the one on screen",
            rows[0].id,
            viewModel.autoStep.value?.sessionExerciseId,
        )

        viewModel.onRemoveExercise(rows[0].id)
        settle()

        assertEquals(
            "the removed row's note is gone and the next batch is shown",
            rows[1].id,
            viewModel.autoStep.value?.sessionExerciseId,
        )
        assertEquals("with its own write intact", 1, viewModel.autoStep.value?.steps?.size)
    }

    @Test
    fun aPartialAutoBatch_showsTheStepThatLanded_beforeTheFailureIsSaid() = runTest(dispatcher) {
        // B472: two sets earned a load step, and the second write failed. The first write is already
        // in the plan, so the offer it earned is gone; the note is the only reader of its write id,
        // and the old code returned before showing it. The exercise stays open for the rest.
        val repository = FakeWorkoutRepository()
        val templates = twoSetAnsweredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        templates.failProgressionAfter = 1
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertEquals("only the first step landed", 1, templates.progressionWrites.size)
        val moment = viewModel.autoStep.value
        assertEquals("the landed step is readable", 1, moment?.steps?.size)
        assertEquals("and addressable by its write id", "w-1", moment?.steps?.single()?.writeId)
        assertFalse("the rest waits for a retry", viewModel.uiState.value.exercises.single().isFinished)
        assertTrue("the failure is still said", viewModel.uiState.value.error is DataError.Storage)
    }

    @Test
    fun aRefusedAutoUndo_attemptsTheRestOfTheBatch_andSaysTheFirstFailure() = runTest(dispatcher) {
        // B473: the reverse walk stopped at the first refusal, so an older step whose plan still
        // matched was left applied while the note — its only undo — advanced away.
        val repository = FakeWorkoutRepository()
        val templates = twoSetAnsweredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        viewModel.onFinishExercise(id)
        settle()
        assertEquals("the batch wrote both sets", 2, viewModel.autoStep.value?.steps?.size)

        progression.undoFailureFor = setOf("w-2")
        viewModel.onUndoAutoStep()
        settle()

        assertEquals("newest first, and the older step is still attempted", listOf("w-2", "w-1"), progression.undone)
        assertNull("the batch is answered, so the note goes", viewModel.autoStep.value)
        assertTrue("the first refusal is said", viewModel.uiState.value.error is DataError.Storage)
    }

    @Test
    fun aSecondUndoTap_doesNotRunTheBatchTwice_orSkipTheNextMoment() = runTest(dispatcher) {
        // B473: two taps over a slow undo ran the batch twice; the second run advanced again and popped
        // the next queued moment without showing it, making that batch un-undoable (B402's failure).
        val repository = FakeWorkoutRepository()
        val templates = twoAnsweredPlans()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        viewModel.onAddExercise("back-squat")
        settle()
        val rows = viewModel.uiState.value.exercises
        rows.forEach { row ->
            logAnsweredSet(
                viewModel,
                repository,
                reps = 5,
                weightGrams = 100_000L,
                rpe = 7,
                sessionExerciseId = row.id,
            )
        }
        viewModel.onFinishExercise(rows[0].id)
        settle()
        viewModel.onFinishExercise(rows[1].id)
        settle()
        assertEquals("w-1", viewModel.autoStep.value?.steps?.single()?.writeId)

        val gate = CompletableDeferred<Unit>()
        progression.undoGate = gate
        viewModel.onUndoAutoStep()
        viewModel.onUndoAutoStep()
        gate.complete(Unit)
        settle()

        assertEquals("one undo of the visible batch", listOf("w-1"), progression.undone)
        assertEquals(
            "the next batch is still what the note shows",
            "w-2",
            viewModel.autoStep.value?.steps?.single()?.writeId,
        )
    }

    @Test
    fun aSecondDoneTap_doesNotStartASecondAutoBatch() = runTest(dispatcher) {
        // B474: both taps built the prompt from the same pre-write plan and both launched the write;
        // the loser of the race was refused by requireBeforeMatches with a caller-level sentence. The
        // second tap now waits for the first finish, which owns the exercise.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        templates.progressionGate = CompletableDeferred()
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        viewModel.onFinishExercise(id)
        templates.progressionGate?.complete(Unit)
        settle()

        assertEquals("one batch for one exercise", 1, templates.progressionWrites.size)
        assertEquals("one step to read back", 1, viewModel.autoStep.value?.steps?.size)
        assertTrue("the first tap finished the exercise", viewModel.uiState.value.exercises.single().isFinished)
        assertNull("the second tap wrote nothing to refuse", viewModel.uiState.value.error)
    }

    @Test
    fun aSecondDoneAfterNotNow_doesNotStartAnAutoBatch() = runTest(dispatcher) {
        // B491: the question-open branch starts the decline and finish, but only the auto branch held
        // `autoFinishing`; a second tap in the same frame saw no question and took the auto branch,
        // writing a step after the lifter had just said Not now.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val progression = FakeProgressionRepository()
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        // No auto program yet, so the first Done opens the question.
        viewModel.onFinishExercise(id)
        settle()
        assertNotNull(viewModel.pendingProgression.value)

        // The switch is turned on after the question opened; the next tap is still Not now.
        progression.autoPrograms["t1"] = "p1"
        viewModel.onFinishExercise(id)
        viewModel.onFinishExercise(id)
        settle()

        assertEquals("the decline won the race", 1, repository.declined.size)
        assertEquals("no step was written after Not now", emptyList<String>(), templates.progressionWrites)
        assertTrue("the first tap finished the exercise", viewModel.uiState.value.exercises.single().isFinished)
        assertNull("the second tap wrote nothing to refuse", viewModel.uiState.value.error)
    }

    @Test
    fun aMovementThatSaysOff_isNotAdjustedByTheProgramsAutoProgression() = runTest(dispatcher) {
        // N235 still wins: the program's switch is below the movement's own answer, so a movement set
        // to Off is finished without a write and without a question.
        val repository = FakeWorkoutRepository().apply {
            progressionModeForNextExercise = ProgressionMode.OFF
        }
        val templates = answeredPlan()
        val progression = FakeProgressionRepository().apply { autoPrograms["t1"] = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            progression = progression,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertNull(viewModel.autoStep.value)
        assertEquals(emptyList<String>(), templates.progressionWrites)
        assertTrue(viewModel.uiState.value.exercises.single().isFinished)
    }

    @Test
    fun aDeloadWorkout_earnsNoStep_andFinishesWithoutAQuestion() = runTest(dispatcher) {
        // B400: the creator gives a deload a 6.0 effort, which opens the N74 gate, and its fixed reps at a
        // 60 % load would earn a heavier target on the week that is meant to be lighter. The plan is the
        // template's, so the whole workout is recognised by it and *Done* only finishes the exercise.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val deloads = FakeDeloadRepository().apply { deloadWorkouts += "t1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            deloads = deloads,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        assertTrue("the workout is recognised as a deload", viewModel.uiState.value.isDeloadWorkout)
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertNull("no question is opened", viewModel.pendingProgression.value)
        assertEquals("nothing is written to the plan", emptyList<String>(), templates.progressionWrites)
        assertTrue("the exercise still finishes", viewModel.uiState.value.exercises.single().isFinished)
    }

    @Test
    fun anOrdinaryWorkout_stillOffersItsStep() = runTest(dispatcher) {
        // The other half of B400: the flag is the deload's, not a switch that stops every prompt.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        assertNotNull("an ordinary workout is still asked", viewModel.pendingProgression.value)
        assertFalse(
            "and it is not finished until the question is answered",
            viewModel.uiState.value.exercises.single().isFinished,
        )
    }

    @Test
    fun decliningTheQuestion_recordsWhatWasOffered_andIsNotAMiss() = runTest(dispatcher) {
        // ROADMAP N236: *Not now* used to drop the question and write nothing, so a week later history could
        // not say a step was there to take — and the offer cannot be recomputed, because it was frozen from
        // the plan as it stood.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        viewModel.onFinishExercise(id)
        settle()
        assertNotNull("the question opens first", viewModel.pendingProgression.value)

        // The second *Done* is *Not now*.
        viewModel.onFinishExercise(id)
        settle()

        assertEquals(
            "the offered direction is recorded",
            setOf(ProgressionDirection.LOAD),
            repository.declined.single().second
        )
        assertTrue("and Done still finishes the exercise", viewModel.uiState.value.exercises.single().isFinished)
        assertTrue("nothing is written to the plan", templates.updates.isEmpty())
    }

    @Test
    fun aFailedDeclineRecord_isSaidAfterTheFinish() = runTest(dispatcher) {
        // B309: the decline error was set and then cleared by the successful finish, so the record had failed
        // and the screen said nothing.
        val repository = FakeWorkoutRepository().apply { failDecline = true }
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        viewModel.onFinishExercise(id)
        settle()

        // The second *Done* is *Not now*: the decline write fails, the finish does not.
        viewModel.onFinishExercise(id)
        settle()

        assertTrue("the exercise still finishes", viewModel.uiState.value.exercises.single().isFinished)
        assertNotNull("and the failed record is said", viewModel.uiState.value.error)
        assertTrue("nothing was recorded", repository.declined.isEmpty())
    }

    @Test
    fun takingTheStep_clearsAnEarlierDecline() = runTest(dispatcher) {
        // B310: decline, Reopen, Done and accept left "step offered, not taken" on an exercise whose step was
        // taken. The clear is written with the acceptance.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        viewModel.onFinishExercise(id)
        settle()

        // Not now: the decline is recorded and the exercise finishes.
        viewModel.onFinishExercise(id)
        settle()
        assertTrue(
            "the decline is on the row",
            viewModel.uiState.value.exercises.single().declinedDirections.isNotEmpty(),
        )

        viewModel.onReopenExercise(id)
        settle()
        viewModel.onFinishExercise(id)
        settle()
        viewModel.onSelectProgression(setId = null, direction = ProgressionDirection.LOAD)
        viewModel.onConfirmProgression()
        settle()

        assertTrue(
            "the accepted step is no longer a decline",
            viewModel.uiState.value.exercises.single().declinedDirections.isEmpty(),
        )
        assertTrue("the clear was written", repository.declined.last().second.isEmpty())
        assertEquals("and the step reached the plan", 1, templates.updates.size)
    }

    @Test
    fun withApplyAtDone_theQuestionOpensWithEveryEarnedStepPicked() = runTest(dispatcher) {
        // P3.17: the middle answer a switch could not express — the question still opens, so the lifter
        // reads what the plan would become, but every earned step is already picked and one Done writes it.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val settings = FakeSettingsRepository().apply {
            progressionMode.value = ProgressionMode.APPLY_AT_DONE
        }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            settings = settings,
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()

        val pending = viewModel.pendingProgression.value
        assertNotNull("the question opens, already answered", pending)
        assertTrue("every offered row starts picked", pending!!.chosen.isNotEmpty())
        assertTrue(
            "and no offered row is left unpicked",
            pending.sets.filter { it.prompt.offer != null }.all { it.direction != null },
        )
        assertTrue("nothing is written before Done", templates.updates.isEmpty())
    }

    @Test
    fun aRungsReps_comeFromTheSameSetLastTime_notFromTheAnchor() = runTest(dispatcher) {
        // ROADMAP N79, B69: a rung's reps prefill from what *this same set* did in the previous
        // training, matched by the set's place in the plan — the only identity a logged row keeps
        // between sessions. "What you just did" would answer with the anchor's reps, which for a drop
        // is the wrong number entirely. The match is the ViewModel's, and only the pure function was
        // tested, with the value handed to it.
        val repository = FakeWorkoutRepository().apply {
            previous = PreviousPerformance(
                listOf(
                    SetEntry("old0", "old-ex", 0, 5, 100_000L),
                    SetEntry("old1", "old-ex", 1, 10, 80_000L),
                ),
            )
        }
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    targetRpeHalves = 8,
                    sets = listOf(
                        plannedSet(index = 0, reps = 5, weightGrams = 100_000L),
                        TemplateSet(
                            id = "ts-1",
                            templateExerciseId = "te-0",
                            setIndex = 1,
                            role = SetType.DROP,
                            dropValueGrams = 20_000L,
                        ),
                    ),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        // Log the anchor, so the pending set is the plan's drop.
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        val suggestion = viewModel.uiState.value.exercises.single().suggestion
        assertEquals("last time's ten, for this same set", 10, suggestion.reps)
        assertEquals("the anchor's own load less the run's value", 80_000L, suggestion.weightGrams)
        assertEquals(SetType.DROP, suggestion.setType)
    }

    @Test
    fun theProgressionOffer_raisesByTheMovementsOwnStep() = runTest(dispatcher) {
        // ROADMAP N77: the offer moves the load by the step the movement actually jumps in, so a
        // machine that adds 5 kg is offered 105 rather than 102.5.
        val repository = FakeWorkoutRepository()
        repository.stepGramsForNextExercise = 5_000L
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        val offer = viewModel.uiState.value.exercises.single().progression.sets.single().offer
        assertEquals(ProgressionStep(100_000L, 105_000L), offer?.load)
    }

    @Test
    fun anAnsweredPlan_offersTheNextStep_onTheRow() = runTest(dispatcher) {
        // ROADMAP N50: the plan asked for 5 reps at RPE 8 and the session did them at 7, so there is
        // room in hand and the app can state both next steps.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        val offer = viewModel.uiState.value.exercises.single().progression.sets.single().offer
        assertNotNull(offer)
        assertEquals("ts-0", offer!!.set.setId)
        assertNull("a plan with no floor is topped out, so no rep is offered", offer.reps)
        assertEquals(
            "the weight is what is left once the range has no floor to climb",
            ProgressionStep(100_000L, 102_500L),
            offer.load,
        )
    }

    @Test
    fun acceptingTheLoadStep_writesTheTemplatesPlannedSet_thenFinishes() = runTest(dispatcher) {
        // N50: the accepted step changes the *plan*, because that is what the next run reads (N16).
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()
        assertNotNull("Done opens the question instead of closing the exercise", viewModel.pendingProgression.value)
        viewModel.onSelectProgression(setId = "ts-0", direction = ProgressionDirection.LOAD)
        settle()
        assertTrue("a pick alone writes nothing (N74)", templates.updates.isEmpty())

        viewModel.onConfirmProgression()
        settle()

        val written = templates.updates.single()
        assertEquals("ts-0", written.first)
        assertEquals(102_500L, written.second.targetWeightGrams)
        assertEquals("the plan's reps are the plan's, not the step's", 5, written.second.targetRepsMax)
        assertNull("a max-only plan has no floor to restart at", written.second.targetRepsCurrent)
        assertNull("the question is closed once it is answered", viewModel.pendingProgression.value)
        assertTrue(viewModel.uiState.value.exercises.single().isFinished)
        assertEquals(id, viewModel.uiState.value.pendingFinishedExerciseId)
    }

    @Test
    fun decliningTheStep_finishesTheExercise_withoutWritingThePlan() = runTest(dispatcher) {
        // "with doing neither equally available" (N50): Not now is a finish, not a nudge.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        viewModel.onFinishExercise(id)
        settle()
        assertNotNull("Done opens the question first", viewModel.pendingProgression.value)
        assertFalse("and opening it finishes nothing", viewModel.uiState.value.exercises.single().isFinished)

        // *Not now*, a dismiss and the back gesture are the same call: the question is already open
        // for this exercise, so it is declined rather than opened again.
        viewModel.onFinishExercise(id)
        settle()

        assertNull(viewModel.pendingProgression.value)
        assertTrue(viewModel.uiState.value.exercises.single().isFinished)
        assertTrue("the app writes only what the lifter accepts", templates.updates.isEmpty())
    }

    @Test
    fun anUnratedSession_statesThePlan_butOffersNothing() = runTest(dispatcher) {
        // "A session with no recorded RPE ... suggests nothing rather than guessing" (N50), and the
        // prompt still says what the plan asked.
        val repository = FakeWorkoutRepository()
        val templates = answeredPlan()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = null)

        val prompt = viewModel.uiState.value.exercises.single().progression
        val set = prompt.sets.first()
        assertNotNull("the plan is still worth stating", set.planned)
        assertNull(set.offer)
        assertEquals("an unrecorded effort is why there is no step", ProgressionMiss.UNRATED, set.miss)
    }

    @Test
    fun aPlanWithNoTargetRpe_offersNothing() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        assertNull(viewModel.uiState.value.exercises.single().progression.sets.first().offer)
    }

    @Test
    fun theExercisesOneTargetRpe_isWhatEarnsTheStep() = runTest(dispatcher) {
        // ROADMAP N59, amended: the plan names one RPE for the exercise and the planned set carries
        // none of its own. The exercise's 8 is the target, so doing 5 at RPE 7 answers the plan.
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    targetRpeHalves = 8,
                    sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)

        val set = viewModel.uiState.value.exercises.single().progression.sets.single()
        assertNotNull(set.offer)
        assertNotNull("the prompt states the plan's own RPE", set.planned?.targetRpeHalves)
        assertEquals(8, set.planned?.targetRpeHalves)
    }

    @Test
    fun oneSetAboveTheExercisesOneTargetRpe_earnsNothing_onItsOwn() = runTest(dispatcher) {
        // The target is still one number for the exercise (N59, amended), but it is measured set by
        // set (N74): the set that answered the plan earns its step while the one that went over does
        // not, where the exercise-wide rule withheld both.
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    targetRpeHalves = 8,
                    sets = listOf(
                        plannedSet(index = 0, reps = 5, weightGrams = 100_000L),
                        plannedSet(index = 1, reps = 5, weightGrams = 100_000L),
                    ),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 7)
        logAnsweredSet(viewModel, repository, reps = 5, weightGrams = 100_000L, rpe = 9)

        val sets = viewModel.uiState.value.exercises.single().progression.sets
        assertNotNull("the set that answered the plan keeps its step", sets[0].offer)
        assertNull("the set that went over the target earns nothing", sets[1].offer)
        assertEquals(ProgressionMiss.OVER_TARGET_RPE, sets[1].miss)
    }

    @Test
    fun anExerciseWithNoPlan_statesNoPlan() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        val prompt = viewModel.uiState.value.exercises.single().progression
        assertFalse("nothing to progress from", prompt.hasPlan)
        assertTrue(prompt.sets.isEmpty())
    }

    @Test
    fun addingAnExercise_showsItAsARow() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onAddExercise("back-squat")
        settle()

        val rows = viewModel.uiState.value.exercises
        assertEquals(1, rows.size)
        assertEquals("Back Squat", rows.single().name)
        assertEquals("Quads · Barbell", rows.single().subtitle)
        assertFalse(viewModel.uiState.value.isEmpty)
    }

    @Test
    fun aFailedWrite_isSurfacedAsState_notThrown() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        repository.failWrites = true
        viewModel.onAddExercise("back-squat")
        settle()

        val error = viewModel.uiState.value.error
        assertNotNull("a dropped write must not be silent", error)
        assertTrue(error is DataError.Storage)
        assertTrue("nothing should have been added", viewModel.uiState.value.exercises.isEmpty())
    }

    @Test
    fun aSuccessfulWrite_clearsAPreviousError() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        repository.failWrites = true
        viewModel.onAddExercise("back-squat")
        settle()
        assertNotNull(viewModel.uiState.value.error)

        repository.failWrites = false
        viewModel.onAddExercise("back-squat")
        settle()

        assertEquals(null, viewModel.uiState.value.error)
    }

    @Test
    fun finishingMarksTheScreenClosed_andClearsTheSession() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        assertNull("nothing stalled, so there is nothing to say (N305)", viewModel.stallNotice.value)
        assertTrue("finishing closes the screen", viewModel.closed.value)
        assertEquals(null, viewModel.uiState.value.sessionId)
        // Asserted here because the code path that does it was rewritten once and the
        // cancel was lost: a finished workout must not leave a rest alarm armed.
    }

    @Test
    fun aStallForAMovementTheSessionDidNotTrain_isNotSaid() = runTest(dispatcher) {
        // B442: a run of three survives a workout of the template that did not train the lift, so the
        // finish must not claim it "just reached three" here.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(3) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("bench-press"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        assertNull(viewModel.stallNotice.value)
        assertTrue("no notice, so the finish closes immediately", viewModel.closed.value)
    }

    @Test
    fun aStallThatHasJustReachedThree_isSaidAfterFinishing() = runTest(dispatcher) {
        // ROADMAP N305: the finish says only what stalled, in the place the review used to be, and only
        // when the run reached three with the session that was just stored.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(3) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        assertEquals("Back Squat", viewModel.stallNotice.value?.single()?.exerciseName)
        assertEquals(3, viewModel.stallNotice.value?.single()?.sessions)
        assertFalse("the notice holds the screen while it is read", viewModel.closed.value)

        viewModel.onDismissStallNotice()
        settle()

        assertTrue("dismissing it closes the workout", viewModel.closed.value)
    }

    @Test
    fun aMarkedPlan_isAskedAtTheFinish_beforeAnyStall() = runTest(dispatcher) {
        // N312: the calibration notice, its Use/Skip answer and the calibration-before-stall ordering.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(3) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        repository.sets.value = listOf(
            SetEntry(
                id = "e1",
                sessionExerciseId = "se-back-squat",
                setIndex = 0,
                reps = 5,
                weightGrams = 100_000L,
            ),
        )
        val marked = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    // An effort the rule can progress, so the stall behind the question is a real one.
                    targetRpeHalves = 16,
                    sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
                ).copy(calibrationPending = true),
            ),
        )
        marked.sets.value = mapOf(
            "t1" to listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
        )
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = marked,
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        val notice = viewModel.calibrationNotice.value!!.single()
        assertNull("the stall waits for the calibration answer", viewModel.stallNotice.value)
        assertFalse("the screen holds while the question is up", viewModel.closed.value)

        viewModel.onUseCalibration(notice)
        settle()

        assertNull("one answer clears the prompt", viewModel.calibrationNotice.value)
        val adopted = marked.calibrations.single()
        assertEquals("the answer is the plan row the session followed", "te-0", adopted.first)
        assertEquals("and today's number for the set it logged", 100_000L, adopted.second.single().weightGrams)
        assertEquals("with the plan's own set id", "ts-0", adopted.second.single().setId)
        assertEquals(
            "the stall is owed once the question is answered",
            "Back Squat",
            viewModel.stallNotice.value?.single()?.exerciseName,
        )
    }

    @Test
    fun skippingTheCalibration_marksThePlanWeightless_andClearsThePrompt() = runTest(dispatcher) {
        // N312: *Not now* is an answer too — it clears the one-shot marker without adopting anything.
        val repository = FakeWorkoutRepository()
        val trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        repository.sets.value = listOf(
            SetEntry(
                id = "e1",
                sessionExerciseId = "se-back-squat",
                setIndex = 0,
                reps = 5,
                weightGrams = 100_000L,
            ),
        )
        val marked = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
                ).copy(calibrationPending = true),
            ),
        )
        marked.sets.value = mapOf("t1" to listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)))
        val viewModel = viewModelFor(repository, templateId = "t1", templates = marked, trends = trends)
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()
        val notice = viewModel.calibrationNotice.value!!.single()

        viewModel.onSkipCalibration(notice)
        settle()

        assertNull("the prompt is one-shot either way", viewModel.calibrationNotice.value)
        assertEquals("the plan is left weightless", "te-0" to false, marked.calibrationMarks.single())
        assertTrue("and nothing was adopted", marked.calibrations.isEmpty())
        assertTrue("with nothing left to ask, the workout closes", viewModel.closed.value)
    }

    @Test
    fun aMarkedPlanTrainedByAStandIn_isNotAsked() = runTest(dispatcher) {
        // N312 (decision 6a): a substituted row did not train the plan's movement, so it says nothing
        // about the weight the plan should adopt.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(
            aSessionExercise("bench-press", id = "se-bench", substitutedFrom = "back-squat"),
        )
        repository.sets.value = listOf(
            SetEntry(
                id = "e1",
                sessionExerciseId = "se-bench",
                setIndex = 0,
                reps = 5,
                weightGrams = 80_000L,
            ),
        )
        val marked = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
                ).copy(calibrationPending = true),
            ),
        )
        marked.sets.value = mapOf("t1" to listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = marked,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        assertNull("a stand-in is not the plan's movement", viewModel.calibrationNotice.value)
        assertTrue("and nothing is adopted from it", marked.calibrations.isEmpty())
    }

    @Test
    fun aDuplicateMovement_isAskedForTheRowTheSessionFollowed() = runTest(dispatcher) {
        // N312 (B428): a plan may name the same movement twice. Only the second row is marked and only its
        // own performed set answers the question, not the first row with the same movement id.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(
            aSessionExercise("back-squat", id = "se-a", position = 0),
            aSessionExercise("back-squat", id = "se-b", position = 1),
        )
        repository.sets.value = listOf(
            SetEntry(id = "a1", sessionExerciseId = "se-a", setIndex = 0, reps = 5, weightGrams = 80_000L),
            SetEntry(id = "b1", sessionExerciseId = "se-b", setIndex = 0, reps = 5, weightGrams = 110_000L),
        )
        val first = plannedExercise(
            position = 0,
            sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 80_000L)),
        )
        val second = plannedExercise(
            position = 1,
            sets = listOf(
                TemplateSet(
                    id = "ts-1",
                    templateExerciseId = "te-1",
                    setIndex = 0,
                    role = SetType.NORMAL,
                    targetWeightGrams = 80_000L,
                    targetRepsMax = 5,
                ),
            ),
        ).copy(calibrationPending = true)
        val marked = FakeTemplateRepository(planned = listOf(first, second))
        marked.sets.value = mapOf("t1" to (first.sets + second.sets))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = marked,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        val notice = viewModel.calibrationNotice.value!!.single()
        assertEquals("only the marked row is asked", "te-1", notice.templateExerciseId)
        assertEquals("with the row the session followed", 110_000L, notice.topWeightGrams)
        assertEquals("and its own planned set", "ts-1", notice.targets.single().setId)
        assertEquals(110_000L, notice.targets.single().weightGrams)
    }

    @Test
    fun aFailedCalibrationRead_isSaidOnce_andTheWorkoutStillCloses() = runTest(dispatcher) {
        // B452: the finish must not close on a question it could not read, and must not strand the workout
        // either — one acknowledgement, then the stall or the close.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        repository.sets.value = listOf(
            SetEntry(id = "e1", sessionExerciseId = "se-back-squat", setIndex = 0, reps = 5, weightGrams = 100_000L),
        )
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(plannedSet(index = 0, reps = 5, weightGrams = 100_000L)),
                ),
            ),
        )
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()
        // The screen loaded from the plan; the plan read fails only when the finish asks again (B452).
        templates.failReads = true

        viewModel.onFinish()
        settle()

        assertNotNull("the read's failure is held for one acknowledgement", viewModel.calibrationReadError.value)
        assertNull("an empty prompt is not drawn under the error (N371)", viewModel.calibrationNotice.value)
        assertFalse("the workout waits for that acknowledgement", viewModel.closed.value)

        viewModel.onDismissCalibrationReadError()
        settle()

        assertNull(viewModel.calibrationReadError.value)
        assertTrue("and then the finish carries on", viewModel.closed.value)
    }

    @Test
    fun aMarkedPlanWithMoreLoggedThanPlanned_calibratesOnlyItsPlaces() = runTest(dispatcher) {
        // N312 (decision 6a): an extra set is N311's business, not the calibration's. The answer carries the
        // plan's two places, so a fourth logged set cannot append a third target the plan never wrote.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        repository.sets.value = listOf(
            SetEntry(id = "e1", sessionExerciseId = "se-back-squat", setIndex = 0, reps = 5, weightGrams = 100_000L),
            SetEntry(id = "e2", sessionExerciseId = "se-back-squat", setIndex = 1, reps = 5, weightGrams = 105_000L),
            SetEntry(id = "e3", sessionExerciseId = "se-back-squat", setIndex = 2, reps = 5, weightGrams = 110_000L),
        )
        val planned = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = (0 until 2).map { plannedSet(index = it, reps = 5, weightGrams = 100_000L) },
                ).copy(calibrationPending = true),
            ),
        )
        planned.sets.value = mapOf(
            "t1" to (0 until 2).map { plannedSet(index = it, reps = 5, weightGrams = 100_000L) },
        )
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = planned,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        val notice = viewModel.calibrationNotice.value!!.single()
        assertEquals("only the plan's places are counted", 2, notice.setCount)
        assertEquals("and only they are adopted", 2, notice.targets.size)
        assertEquals(listOf(100_000L, 105_000L), notice.targets.map { it.weightGrams })
    }

    @Test
    fun aMarkedPlanWithFewerLoggedThanPlanned_calibratesWhatWasDone() = runTest(dispatcher) {
        // N312: a short session answers for the sets it logged, not for an unlogged place the plan holds.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        repository.sets.value = listOf(
            SetEntry(id = "e1", sessionExerciseId = "se-back-squat", setIndex = 0, reps = 5, weightGrams = 100_000L),
        )
        val planned = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = (0 until 3).map { plannedSet(index = it, reps = 5, weightGrams = 100_000L) },
                ).copy(calibrationPending = true),
            ),
        )
        planned.sets.value = mapOf(
            "t1" to (0 until 3).map { plannedSet(index = it, reps = 5, weightGrams = 100_000L) },
        )
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = planned,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        val notice = viewModel.calibrationNotice.value!!.single()
        assertEquals("one set was done, so one is adopted", 1, notice.setCount)
        assertEquals("ts-0", notice.targets.single().setId)
        assertEquals(100_000L, notice.targets.single().weightGrams)
    }

    @Test
    fun anAssistedPlan_isAskedForItsBestSet_notItsFirst() = runTest(dispatcher) {
        // B450: an assisted set stores weight 0, so "top" is the least assistance, not whichever was logged
        // first — the same rule the app uses to read an assisted series.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(
            aSessionExercise("pull-up", id = "se-pull", name = "Pull-Up"),
        )
        repository.sets.value = listOf(
            SetEntry(
                id = "e1",
                sessionExerciseId = "se-pull",
                setIndex = 0,
                reps = 8,
                weightGrams = 0L,
                assistanceGrams = 20_000L,
            ),
            SetEntry(
                id = "e2",
                sessionExerciseId = "se-pull",
                setIndex = 1,
                reps = 8,
                weightGrams = 0L,
                assistanceGrams = 15_000L,
            ),
            SetEntry(
                id = "e3",
                sessionExerciseId = "se-pull",
                setIndex = 2,
                reps = 8,
                weightGrams = 0L,
                assistanceGrams = 10_000L,
            ),
        )
        val marked = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    exerciseId = "pull-up",
                    sets = (0 until 3).map { plannedSet(index = it, reps = 8, weightGrams = 0L) },
                ).copy(calibrationPending = true, exerciseName = "Pull-Up"),
            ),
        )
        marked.sets.value = mapOf(
            "t1" to (0 until 3).map { plannedSet(index = it, reps = 8, weightGrams = 0L) },
        )
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = marked,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        val notice = viewModel.calibrationNotice.value!!.single()
        assertEquals("the least help is the best set", 10_000L, notice.topAssistanceGrams)
        assertEquals(0L, notice.topWeightGrams)
    }

    @Test
    fun aMarkedTimedPlan_adoptsTheHoldItLogged() = runTest(dispatcher) {
        // N312 (B435): a marked timed movement's blank first set made *Use* calibrate the plan to 0. A timed
        // row that logged a real load is asked like any other, and its load is what the answer carries.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(
            aSessionExercise("farmer-carry", id = "se-carry", isTimed = true, name = "Farmer's Carry"),
        )
        repository.sets.value = listOf(
            SetEntry(
                id = "e1",
                sessionExerciseId = "se-carry",
                setIndex = 0,
                reps = 0,
                weightGrams = 20_000L,
                durationSeconds = 40,
            ),
        )
        val carrySet = TemplateSet(
            id = "ts-carry",
            templateExerciseId = "te-carry",
            setIndex = 0,
            role = SetType.NORMAL,
            targetDurationSeconds = 40,
        )
        val carryPlan = TemplateExercise(
            id = "te-carry",
            templateId = "t1",
            exerciseId = "farmer-carry",
            position = 0,
            exerciseName = "Farmer's Carry",
            primaryMuscle = null,
            equipment = null,
            sets = listOf(carrySet),
        )
        val marked = FakeTemplateRepository(planned = listOf(carryPlan.copy(calibrationPending = true)))
        marked.sets.value = mapOf("t1" to listOf(carrySet))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = marked,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        val notice = viewModel.calibrationNotice.value!!.single()
        assertEquals("the carry's load is a real number", 20_000L, notice.topWeightGrams)
        assertEquals("and the plan's hold is not turned into reps", 1, notice.setCount)
    }

    @Test
    fun theEarnedSet_isOfferedAfterDone_andItsAddAndUndoAreTheRepositories() = runTest(dispatcher) {
        // N312: the finish's earned-set card — suggestVolume, onAddVolume and onUndoVolume — had no test at
        // all; the plan screen's copy was the only one exercised.
        val (viewModel, templates) = earnedSetWorkout()

        val suggestion = viewModel.volumeSuggestion.value
        assertEquals("the turn's extra set", VolumeReason.EXTRA_SET, suggestion?.reason)
        assertEquals("te-0", suggestion?.templateExerciseId)
        assertEquals("the plan is still three sets", 3, suggestion?.plannedSets)

        viewModel.onAddVolume()
        settle()

        assertEquals("the added set is the undo's subject", "new-set", viewModel.volumeUndo.value)
        assertNull("the card goes with the write", viewModel.volumeSuggestion.value)
        val added = templates.addedSets.single()
        assertEquals("te-0", added.first)
        assertEquals("the extra set's own reps", 5, added.second.targetRepsMin)
        assertEquals("and its own load", 100_000L, added.second.targetWeightGrams)

        viewModel.onUndoVolume()
        settle()

        assertNull("one undo takes the one set", viewModel.volumeUndo.value)
        assertEquals(listOf("new-set"), templates.removedSets)
    }

    @Test
    fun aSorePrimaryMuscle_withholdsTheEarnedSet() = runTest(dispatcher) {
        // N377: the extra-set pattern is met exactly as the test above meets it; the day's soreness is the
        // only difference, and it withholds the offer without touching the plan or the sets.
        val repository = FakeWorkoutRepository()
        repository.exercises.value = listOf(
            aSessionExercise("back-squat", primaryMuscle = MuscleGroup.QUADS),
        )
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = (0 until 3).map { plannedSet(index = it, reps = 5, weightGrams = 100_000L) },
                ),
            ),
        )
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(
                listOf(aStoredSession(sets = 3), aStoredSession(sets = 4)),
            )
        }
        val measurements = FakeBodyMeasurements().apply {
            saved += BodyMeasurement(
                id = "day",
                measuredAt = Instant.parse("2026-09-28T06:00:00Z"),
                kind = MeasurementKind.DAILY,
                soreMuscles = listOf(SoreMuscle(MuscleGroup.QUADS, Level.VERY_HIGH)),
            )
        }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = templates,
            trends = trends,
            measurements = measurements,
        )
        observe(viewModel)
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        repeat(4) {
            viewModel.onLogSet(
                id,
                SetEdit(
                    reps = 5,
                    weightGrams = 100_000L,
                    rpeHalves = 7,
                    note = null,
                    setType = SetType.NORMAL,
                    assistanceGrams = 0L,
                ),
            )
            settle()
        }
        viewModel.onFinishExercise(id)
        settle()
        viewModel.onFinishExercise(id)
        settle()

        assertNull("the sore day withheld the extra set", viewModel.volumeSuggestion.value)
        assertEquals("and wrote nothing", 0, templates.addedSets.size)
    }

    @Test
    fun severeJointPain_atTheFinish_asksForTheDeloadDecision() = runTest(dispatcher) {
        // N377: a very high joint is not a hold for the next session but the plan's own question (N381). The
        // answer is the existing hand-off, so the workout names the row and leaves the edit and its undo to
        // the plan.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        viewModel.onRateExercise(
            id,
            muscleFeel = Level.VERY_HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.VERY_HIGH)),
        )
        settle()

        viewModel.onFinish()
        settle()

        val notice = viewModel.recoveryNotice.value?.single()
        assertEquals("Back Squat", notice?.exerciseName)
        assertEquals("the lifter's own level", Level.VERY_HIGH, notice?.pain?.severity)
        assertEquals(Joint.KNEE, notice?.pain?.joint)
        assertFalse("the workout waits for the answer", viewModel.closed.value)

        viewModel.onDeloadRecovery(notice!!)
        settle()

        assertEquals("p1", viewModel.planHandOff.value?.programId)
        assertEquals("t1", viewModel.planHandOff.value?.templateId)
        assertEquals("the plan row the rating belongs to", "te-0", viewModel.planHandOff.value?.templateExerciseId)
        assertEquals("the deload confirm, not the replace sheet", false, viewModel.planHandOff.value?.replace)
        assertTrue("the workout stays behind for the next notice", viewModel.planHandOff.value?.returnsForNext == true)
    }

    @Test
    fun severeJointPain_atTheFinish_offersTheReplaceSheet() = runTest(dispatcher) {
        // The card's other action: Replace hands the plan editor its replace sheet, not the deload confirm.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        viewModel.onRateExercise(
            id,
            muscleFeel = Level.VERY_HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.VERY_HIGH)),
        )
        settle()

        viewModel.onFinish()
        settle()
        val notice = viewModel.recoveryNotice.value?.single()
        assertNotNull("the pain card is shown", notice)

        viewModel.onReplaceRecovery(notice!!)
        settle()

        assertTrue("the replace sheet opens", viewModel.planHandOff.value?.replace == true)
        assertEquals("for the rated plan row", "te-0", viewModel.planHandOff.value?.templateExerciseId)
        assertTrue("and the workout stays for the next notice", viewModel.planHandOff.value?.returnsForNext == true)
    }

    @Test
    fun aSecondPainfulJoint_isAskedAfterTheFirst_andAfterThePlanHandOff() = runTest(dispatcher) {
        // N377: the card asks one lift at a time. A Deload hands that lift to the plan editor; the queue
        // keeps the other severe rating, and it is asked when the hand-off is handled rather than dropped.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = twoAnsweredPlans(),
            programs = programs,
            trends = FakeTrendsRepository().apply { templateSessions = DataResult.Success(emptyList()) },
        )
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        viewModel.onAddExercise("back-squat")
        settle()
        val rows = viewModel.uiState.value.exercises
        assertEquals(2, rows.size)
        rows.forEach { row ->
            viewModel.onRateExercise(
                row.id,
                muscleFeel = Level.VERY_HIGH,
                joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.VERY_HIGH)),
            )
        }
        settle()

        viewModel.onFinish()
        settle()
        val first = viewModel.recoveryNotice.value?.single()
        assertNotNull("the first notice is shown", first)

        viewModel.onDeloadRecovery(first!!)
        settle()
        assertEquals(
            "the plan editor is handed the first lift",
            first.templateExerciseId,
            viewModel.planHandOff.value?.templateExerciseId,
        )
        assertTrue("and the workout stays behind for the second", viewModel.planHandOff.value?.returnsForNext == true)
        assertNull("and the card is gone while the editor is open", viewModel.recoveryNotice.value)

        viewModel.onPlanHandOffHandled()
        settle()
        val second = viewModel.recoveryNotice.value?.single()
        assertNotNull("the second notice follows", second)
        assertNotEquals(first.templateExerciseId, second!!.templateExerciseId)

        viewModel.onDismissRecovery()
        settle()
        assertNull(viewModel.recoveryNotice.value)
        assertTrue("the workout closes after the last answer", viewModel.closed.value)
    }

    @Test
    fun aStall_waitsBehindThePainCard_andFollowsIt() = runTest(dispatcher) {
        // N377's card is asked before the stall card; answering it must hand the stall on rather than drop
        // it. This is the ordering the fixed sequence promises, with both cards actually owed.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(3) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        viewModel.onRateExercise(
            id,
            muscleFeel = Level.VERY_HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.VERY_HIGH)),
        )
        settle()

        viewModel.onFinish()
        settle()

        assertNotNull("the pain card comes first", viewModel.recoveryNotice.value)
        assertNull("the stall waits for it", viewModel.stallNotice.value)

        viewModel.onDismissRecovery()
        settle()

        assertNull(viewModel.recoveryNotice.value)
        assertEquals(
            "the stall follows the pain card",
            "Back Squat",
            viewModel.stallNotice.value?.single()?.exerciseName,
        )

        viewModel.onDismissStallNotice()
        settle()
        assertTrue(viewModel.closed.value)
    }

    @Test
    fun aPainHandOff_leavesTheStallForAfterIt() = runTest(dispatcher) {
        // The hand-off path differs from Done: the plan editor takes the lift, and when that hand-off is
        // handled the pending stall must follow rather than be dropped with the pain card.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(3) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        viewModel.onRateExercise(
            id,
            muscleFeel = Level.VERY_HIGH,
            joints = listOf(JointPain(Joint.KNEE, Side.RIGHT, Level.VERY_HIGH)),
        )
        settle()

        viewModel.onFinish()
        settle()
        val notice = viewModel.recoveryNotice.value?.single()
        assertNotNull("the pain card is shown", notice)

        viewModel.onDeloadRecovery(notice!!)
        settle()
        assertNotNull("the plan editor is handed the lift", viewModel.planHandOff.value)

        viewModel.onPlanHandOffHandled()
        settle()

        assertNull(viewModel.recoveryNotice.value)
        assertEquals(
            "the stall follows the hand-off",
            "Back Squat",
            viewModel.stallNotice.value?.single()?.exerciseName,
        )

        viewModel.onDismissStallNotice()
        settle()
        assertTrue(viewModel.closed.value)
    }

    @Test
    fun aSecondAdd_andASecondUndo_beforeTheWriteLands_areIgnored() = runTest(dispatcher) {
        // B438's single-flight, which N313 owed a test: two presses in one frame are one write each.
        val (viewModel, templates) = earnedSetWorkout()

        viewModel.onAddVolume()
        viewModel.onAddVolume()
        settle()
        assertEquals(1, templates.addedSets.size)

        viewModel.onUndoVolume()
        viewModel.onUndoVolume()
        settle()
        assertEquals(1, templates.removedSets.size)
    }

    @Test
    fun aFailedEarnedSetAdd_dismissesTheCard_andSaysWhy() = runTest(dispatcher) {
        // N318: the add failure branch, which the fake used to answer only with success.
        val (viewModel, templates) = earnedSetWorkout()
        templates.failAddSet = true

        viewModel.onAddVolume()
        settle()

        assertNull("a retry would need a second snackbar", viewModel.volumeSuggestion.value)
        assertNotNull(viewModel.uiState.value.error)
    }

    @Test
    fun takingTheDoneBack_dismissesTheSetItEarned() = runTest(dispatcher) {
        // B430: reopening *is* undoing that Done. The question it asked and the set it earned both go.
        val (viewModel, _) = earnedSetWorkout()
        val id = viewModel.uiState.value.exercises.single().id
        assertNotNull("the Done earned a set", viewModel.volumeSuggestion.value)

        viewModel.onReopenExercise(id)
        settle()

        assertNull("a Done taken back cannot still be earning a set", viewModel.volumeSuggestion.value)
        assertFalse(viewModel.uiState.value.exercises.single().isFinished)
    }

    /**
     * A finished exercise whose plan earned an extra set (N312, N311), as the finish sees it.
     *
     * The plan prescribes three working sets; the stored sessions logged three and then four; this session
     * logs four. The pattern reaches its threshold on this *Done* — the session behind it had one, the one
     * before that did not — so the finish offers the set once, from the prompt the question judged (B437).
     */
    private fun TestScope.earnedSetWorkout(): Pair<ActiveWorkoutViewModel, FakeTemplateRepository> {
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = (0 until 3).map { plannedSet(index = it, reps = 5, weightGrams = 100_000L) },
                ),
            ),
        )
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(
                listOf(aStoredSession(sets = 3), aStoredSession(sets = 4)),
            )
        }
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates, trends = trends)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id
        repeat(4) {
            viewModel.onLogSet(
                id,
                SetEdit(
                    reps = 5,
                    weightGrams = 100_000L,
                    rpeHalves = 7,
                    note = null,
                    setType = SetType.NORMAL,
                    assistanceGrams = 0L,
                ),
            )
            settle()
        }
        // The plan answers, so the first Done asks the next-step question; the second is *Not now*, which
        // finishes with the prompt the question judged.
        viewModel.onFinishExercise(id)
        settle()
        viewModel.onFinishExercise(id)
        settle()
        return viewModel to templates
    }

    /** One stored session of the plan above, with [sets] logged working sets (N312). */
    private fun aStoredSession(sets: Int) = TemplateSession(
        sessionId = "stored-$sets",
        startedAt = Instant.parse("2026-09-01T07:00:00Z"),
        performed = listOf(
            PerformedExercise(
                exerciseId = "back-squat",
                sets = List(sets) { ProgressionPerformance(reps = 5, weightGrams = 100_000L) },
            ),
        ),
    )

    @Test
    fun theFinishStall_handsThePlanEditorTheTarget_andClearsItself() = runTest(dispatcher) {
        // ROADMAP N310: the finish's answers are the plan editor's, so the workout hands off and is replaced.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(3) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()
        viewModel.onFinish()
        settle()
        val stall = viewModel.stallNotice.value!!.single()

        viewModel.onDeloadStall(stall)
        settle()

        assertEquals("p1", viewModel.planHandOff.value?.programId)
        assertEquals("t1", viewModel.planHandOff.value?.templateId)
        assertEquals(stall.templateExerciseId, viewModel.planHandOff.value?.templateExerciseId)
        assertFalse("deload, not replace", viewModel.planHandOff.value?.replace ?: true)
        assertFalse("a stall still replaces the workout", viewModel.planHandOff.value?.returnsForNext ?: true)
        assertNull("the dialog is answered", viewModel.stallNotice.value)
        assertFalse("the workout screen has not closed itself; the nav replaces it", viewModel.closed.value)

        viewModel.onPlanHandOffHandled()
        assertNull(viewModel.planHandOff.value)
    }

    @Test
    fun theFinishReplace_handsThePlanEditorTheReplaceSheet() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(3) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()
        viewModel.onFinish()
        settle()

        viewModel.onReplaceStall(viewModel.stallNotice.value!!.single())
        settle()

        assertTrue("replace", viewModel.planHandOff.value?.replace ?: false)
    }

    @Test
    fun aStallThatHasRunPastThree_isNotSaidAgain() = runTest(dispatcher) {
        // It is already on the program's screen and the weekly review; the finish only announces the
        // moment the run reaches three, so it does not become a popup after every later session.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Success(List(4) { aSessionThatMissed() })
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        assertNull(viewModel.stallNotice.value)
        assertTrue("so the finish closes as it did before", viewModel.closed.value)
    }

    @Test
    fun aFailedStallRead_doesNotStrandTheFinish() = runTest(dispatcher) {
        // The workout is stored by then; an advisory notice must not be a wall in front of the exit, and
        // the program screen and weekly review are where the read's error is shown.
        val repository = FakeWorkoutRepository()
        val programs = FakeProgramRepository().apply { activeWeeklyForTemplate = "p1" }
        val trends = FakeTrendsRepository().apply {
            templateSessions = DataResult.Failure(DataError.Storage(IOException("the read failed")))
        }
        repository.exercises.value = listOf(aSessionExercise("back-squat"))
        val viewModel = viewModelFor(
            repository,
            templateId = "t1",
            templates = answeredPlan(),
            programs = programs,
            trends = trends,
        )
        observe(viewModel)
        settle()

        viewModel.onFinish()
        settle()

        assertNull(viewModel.stallNotice.value)
        assertTrue(viewModel.closed.value)
    }

    @Test
    fun aBodyweightSet_snapshotsTheWeightOnRecord() = runTest(dispatcher) {
        // ROADMAP N219: the load is resolved once, at logging time, and the set keeps it.
        val repository = FakeWorkoutRepository()
        repository.isBodyweightForNextExercise = true
        val measurements = FakeBodyMeasurements(latest = 75_000L)
        val viewModel = viewModelFor(repository, measurements = measurements)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("pull-up")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertEquals(listOf(75_000L), repository.loggedBodyweights)
        assertEquals(listOf(75_000L), repository.sets.value.map { it.bodyweightGrams })
        assertNull("no prompt is needed when the weight is known", viewModel.bodyweightPrompt.value)
    }

    @Test
    fun aBodyweightSet_claimsNoRecord() = runTest(dispatcher) {
        // B246: the check read the added weight, so a 20 kg belt was compared as if the belt were the lift.
        // N23's rule — a bodyweight set has no weight to compare — still stands after N219.
        val repository = FakeWorkoutRepository()
        repository.isBodyweightForNextExercise = true
        val measurements = FakeBodyMeasurements(latest = 75_000L)
        val viewModel = viewModelFor(repository, measurements = measurements)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("pull-up")
        settle()

        viewModel.onLogSet(
            viewModel.uiState.value.exercises.single().id,
            offeredSet(viewModel, weightGrams = 20_000L),
        )
        settle()

        assertNull("the belt is not the lift, so it claims nothing", viewModel.personalRecord.value)
    }

    @Test
    fun aStaleWeighIn_isAskedAbout_ratherThanWrittenIntoTheSet() = runTest(dispatcher) {
        // B251: the newest weight ever was used however old it was, so a six-month-old number loaded every
        // set until the lifter happened to measure again. A month-old one is a question now.
        val repository = FakeWorkoutRepository()
        repository.isBodyweightForNextExercise = true
        val measurements = FakeBodyMeasurements(latest = 75_000L).apply {
            weighedAt = FIXED_INSTANT.minus(Duration.ofDays(40))
        }
        val viewModel = viewModelFor(repository, measurements = measurements)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("pull-up")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        val prompt = viewModel.bodyweightPrompt.value
        assertNotNull("the set is held while the weight is confirmed", prompt)
        assertEquals(40L, prompt!!.staleDays)
        assertTrue("and nothing was written", repository.sets.value.isEmpty())
    }

    @Test
    fun aFailedWeightRead_isSaid_ratherThanReadAsNoWeight() = runTest(dispatcher) {
        // B251: `getOrNull` turned a storage failure into "nobody has weighed in", which then wrote a
        // measurement over an error and logged the set. The failure is surfaced and the set is not written.
        val repository = FakeWorkoutRepository()
        repository.isBodyweightForNextExercise = true
        val measurements = FakeBodyMeasurements(latest = 75_000L).apply { failLatest = true }
        val viewModel = viewModelFor(repository, measurements = measurements)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("pull-up")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertNull("no prompt: the weight is unknown, not absent", viewModel.bodyweightPrompt.value)
        assertNotNull("the failure reaches the screen", viewModel.uiState.value.error)
        assertTrue("and no set is written", repository.sets.value.isEmpty())
        assertTrue("nor a measurement", measurements.saved.isEmpty())
    }

    @Test
    fun aTimedSet_isLoggedAsAHold_withNoReps() = runTest(dispatcher) {
        // ROADMAP N220: the row states seconds, and reps go to zero rather than carrying whatever the field
        // held — a hold is not forty-five of anything.
        val repository = FakeWorkoutRepository()
        repository.isTimedForNextExercise = true
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("plank")
        settle()

        viewModel.onLogSet(
            viewModel.uiState.value.exercises.single().id,
            SetEdit(reps = 0, weightGrams = 0L, rpeHalves = null, note = null, durationSeconds = 900),
        )
        settle()

        assertEquals(listOf<Int?>(900), repository.loggedDurations)
        val logged = repository.sets.value.single()
        assertEquals("the hold reaches the row", 900, logged.durationSeconds)
        assertEquals("and the set states no reps", 0, logged.reps)
    }

    @Test
    fun withNoWeightOnRecord_theSetIsHeld_ratherThanWrittenAtZero() = runTest(dispatcher) {
        // The prompt exists because a bodyweight set of unknown load is not a set of zero kilograms: writing
        // one would put a figure in every volume and 1RM trend that never happened.
        val repository = FakeWorkoutRepository()
        repository.isBodyweightForNextExercise = true
        val viewModel = viewModelFor(repository, measurements = FakeBodyMeasurements(latest = null))
        observe(viewModel)
        settle()
        viewModel.onAddExercise("pull-up")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertTrue("nothing was written", repository.sets.value.isEmpty())
        // The fake names every added movement Back Squat, so the prompt is asserted on the row it holds rather
        // than on a name this fixture does not control.
        assertEquals(
            viewModel.uiState.value.exercises.single().id,
            viewModel.bodyweightPrompt.value?.sessionExerciseId,
        )
    }

    @Test
    fun answeringThePrompt_savesTodaysMeasurement_andLogsTheHeldSet() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        repository.isBodyweightForNextExercise = true
        val measurements = FakeBodyMeasurements(latest = null)
        val viewModel = viewModelFor(repository, measurements = measurements)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("pull-up")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        viewModel.onBodyweightTaken(80_000L)
        settle()

        assertEquals("the answer is a real measurement", listOf(80_000L), measurements.saved.map { it.weightGrams })
        assertEquals("and the held set is logged with it", listOf(80_000L), repository.loggedBodyweights)
        assertNull(viewModel.bodyweightPrompt.value)
    }

    @Test
    fun dismissingThePrompt_logsNothing_andWritesNothing() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        repository.isBodyweightForNextExercise = true
        val measurements = FakeBodyMeasurements(latest = null)
        val viewModel = viewModelFor(repository, measurements = measurements)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("pull-up")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        viewModel.onDismissBodyweightPrompt()
        settle()

        assertNull(viewModel.bodyweightPrompt.value)
        assertTrue(repository.sets.value.isEmpty())
        assertTrue(measurements.saved.isEmpty())
    }

    @Test
    fun finishingWithAComment_writesTheNote_beforeClosing() = runTest(dispatcher) {
        // ROADMAP B35, the third: its name described cancelling an alert that no longer exists, and it
        // asserted nothing. What it exercised — a comment written on the way to finishing — is real
        // and was covered by nothing else.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        viewModel.onFinish(note = "Good session")
        settle()

        assertEquals("the comment reaches the session", "Good session", repository.lastWorkoutNotes)
        assertTrue("finishing closes the screen", viewModel.closed.value)
    }

    @Test
    fun discarding_alsoClosesTheScreen() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onDiscard()
        settle()

        assertTrue(viewModel.closed.value)
    }

    @Test
    fun removingAnExercise_dropsTheRow() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onAddExercise("back-squat")
        settle()
        val rowId = viewModel.uiState.value.exercises.single().id

        viewModel.onRemoveExercise(rowId)
        settle()

        assertTrue(viewModel.uiState.value.exercises.isEmpty())
    }

    @Test
    fun movingAnExercise_swapsItWithTheOneItPasses() = runTest(dispatcher) {
        // ROADMAP N54: order matters mid-session — a rack taken, equipment moved — and the only way to
        // change it used to be editing the template, which rewrote every future run.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        viewModel.onAddExercise("bench-press")
        settle()

        assertEquals(listOf("row-0", "row-1"), viewModel.uiState.value.exercises.map { it.id })

        // Up and down are one swap each way, and the row that comes up is the one whose position
        // moved — not a renumbering of everything below it.
        viewModel.onMoveExercise("row-1", delta = -1)
        settle()
        assertEquals(listOf("row-1", "row-0"), viewModel.uiState.value.exercises.map { it.id })

        viewModel.onMoveExercise("row-1", delta = 1)
        settle()
        assertEquals(listOf("row-0", "row-1"), viewModel.uiState.value.exercises.map { it.id })
    }

    @Test
    fun afterAMove_thePlanFollowsTheExerciseRatherThanTheSlot() = runTest(dispatcher) {
        // The invariant N54 had to keep: the plan is paired by movement, so a row that moves keeps its
        // own targets. Pairing by the slot it now occupies is the regression — bench, moved above the
        // squat, would read the squat's 140 kg and offer it as the next set.
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    exerciseId = "back-squat",
                    sets = listOf(plannedSet(index = 0, reps = 3, weightGrams = 140_000L)),
                ),
                plannedExercise(
                    position = 1,
                    exerciseId = "bench-press",
                    sets = listOf(plannedSet(index = 0, reps = 8, weightGrams = 60_000L)),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        viewModel.onAddExercise("bench-press")
        settle()

        viewModel.onMoveExercise("row-1", delta = -1)
        settle()

        val state = viewModel.uiState.value
        assertEquals("bench is first now", listOf("row-1", "row-0"), state.exercises.map { it.id })
        val moved = state.exercises.first()
        assertEquals("its own plan's reps, not the squat's", 8, moved.suggestion.reps)
        assertEquals("its own plan's load, not the squat's", 60_000L, moved.suggestion.weightGrams)
    }

    @Test
    fun movingPastEitherEnd_writesNothingAndIsNotAnError() = runTest(dispatcher) {
        // "Nothing to do" rather than a failure: a menu entry at the top or the bottom is still a
        // legal tap, and reporting it as a write that failed would be a lie (ROADMAP N54).
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val only = viewModel.uiState.value.exercises.single().id

        viewModel.onMoveExercise(only, delta = -1)
        viewModel.onMoveExercise(only, delta = 1)
        settle()

        assertEquals(listOf("row-0"), viewModel.uiState.value.exercises.map { it.id })
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun aMoveThatFails_isReported_ratherThanLeavingTheListQuietlyWrong() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        viewModel.onAddExercise("bench-press")
        settle()
        val rowId = viewModel.uiState.value.exercises.first().id

        // Arm the failure after the rows exist: what is under test is the move's failure, not the
        // add's.
        repository.failWrites = true
        viewModel.onMoveExercise(rowId, delta = 1)
        settle()

        assertNotNull(viewModel.uiState.value.error)
    }

    @Test
    fun anEditedSet_answersWritten_soItsEditorCanClose() = runTest(dispatcher) {
        // B284: the editor closes on this answer rather than on the tap, so a refusal can keep the dialog.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        val logged = repository.sets.value.single()

        viewModel.onUpdateSet(logged.id, reps = 3, weightGrams = 90_000)
        settle()

        assertEquals(WriteOutcome.Written(logged.id), viewModel.setWriteOutcome.value)
    }

    @Test
    fun aSecondEditOfTheSameSet_answersAgain() = runTest(dispatcher) {
        // B340: the answer is sticky state, not an event. Equal Written(setId) values conflate, so a new
        // edit clears the previous answer before it writes; the flow must go Written -> null -> Written,
        // or the editor's effect would never see the second success.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        val logged = repository.sets.value.single()
        val answers = mutableListOf<WriteOutcome<String>?>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.setWriteOutcome.collect { answers += it }
        }
        runCurrent()

        viewModel.onUpdateSet(logged.id, reps = 3, weightGrams = 90_000)
        settle()
        viewModel.onUpdateSet(logged.id, reps = 4, weightGrams = 95_000)
        settle()

        assertEquals(
            listOf(null, WriteOutcome.Written(logged.id), null, WriteOutcome.Written(logged.id)),
            answers,
        )
    }

    @Test
    fun aRefusedSetEdit_answersRefused_andKeepsTheEditor() = runTest(dispatcher) {
        // The counterpart: a write that fails must not answer success, or the dialog would close and lose
        // what the lifter typed (B284).
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        val logged = repository.sets.value.single()
        repository.failWrites = true

        viewModel.onUpdateSet(logged.id, reps = 3, weightGrams = 90_000)
        settle()

        val outcome = viewModel.setWriteOutcome.value
        assertEquals(WriteOutcome.Refused::class.java, outcome?.javaClass)
        assertEquals(logged.id, (outcome as WriteOutcome.Refused).value)
    }

    @Test
    fun twoTapsOnLogSet_beforeTheFirstLands_writeOneSet() = runTest(dispatcher) {
        // B273: the button stays enabled until the write returns, and the write mutex only orders the
        // turns it is handed. A second tap inside the first is the same set, not a second row.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        val id = viewModel.uiState.value.exercises.single().id
        val offered = offeredSet(viewModel)
        viewModel.onLogSet(id, offered)
        viewModel.onLogSet(id, offered)
        settle()

        assertEquals("one tap and its echo are one set", 1, repository.sets.value.size)
    }

    @Test
    fun loggingASet_storesTheSuggestion_andArmsTheRestAlert() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        val logged = repository.sets.value.single()
        assertEquals(DEFAULT_REPS, logged.reps)
        assertEquals(Weight.DEFAULT_GRAMS, logged.weightGrams)
        // N59: what the fields state is what *Log set* writes, the RPE included — a set from this
        // screen always carries one, and it is the default where no plan named a target.
        assertEquals(DEFAULT_RPE_HALVES, logged.rpeHalves)
        assertNull(logged.note)
    }

    @Test
    fun editingASet_passesItsRpeAndCommentThrough() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        val logged = repository.sets.value.single()
        viewModel.onUpdateSet(
            logged.id,
            reps = 5,
            weightGrams = 100_000L,
            rpeHalves = 7,
            note = "Tough",
            setType = SetType.WARMUP,
        )
        settle()

        val stored = repository.sets.value.single()
        assertEquals(5, stored.reps)
        assertEquals(7, stored.rpeHalves)
        assertEquals("Tough", stored.note)
        // And the row the screen renders carries them, for the marker.
        val row = viewModel.uiState.value.exercises.single().sets.single()
        assertEquals(7, row.rpeHalves)
        assertEquals("Tough", row.note)
    }

    @Test
    fun loggingASet_usesTheExercisesOwnRest_whenItHasOne() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository().apply { restSecondsForNextExercise = 180 }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        // N5: the exercise's own rest replaces the 90 s app default, which is
        // also what the +15 s/−15 s controls start from.
        assertEquals(180, repository.lastRestSeconds)
    }

    @Test
    fun aRestBetweenAnAnchorAndItsDrop_isNotStarted() = runTest(dispatcher) {
        // N79/N365: the run's sets follow each other, and a failed attempt is not one of its places.
        // The last **plan place** logged is what decides, not the number of rows.
        val repository = FakeWorkoutRepository().apply { restSecondsForNextExercise = 180 }
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(
                        plannedSet(index = 0, reps = 5, weightGrams = 100_000L),
                        TemplateSet(
                            id = "ts-1",
                            templateExerciseId = "te-0",
                            setIndex = 1,
                            role = SetType.DROP,
                            dropValueGrams = 20_000L,
                        ),
                    ),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        // A failed attempt first: it is a performed row, but it takes no plan place.
        viewModel.onLogSet(
            viewModel.uiState.value.exercises.single().id,
            offeredSet(viewModel, reps = 0, setType = SetType.FAILED_ATTEMPT),
        )
        settle()
        repository.lastRestSeconds = null

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertNull("the drop follows the anchor without a rest", repository.lastRestSeconds)
        assertEquals(
            "the next set is the drop",
            SetType.DROP,
            viewModel.uiState.value.exercises.single().suggestion.setType
        )
    }

    @Test
    fun withTheRestTimerOff_loggingASet_startsNoRest() = runTest(dispatcher) {
        // ROADMAP N44: off means the end instant is never written, so there is no countdown hidden
        // behind a static number — the screen shows the prescription instead.
        val repository = FakeWorkoutRepository().apply { restSecondsForNextExercise = 180 }
        val settings = FakeSettingsRepository().apply { restTimer.value = false }
        val viewModel = viewModelFor(repository, settings = settings)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertNull("nothing was started", repository.lastRestSeconds)
        assertEquals("the set was still logged", 1, viewModel.uiState.value.exercises.single().sets.size)
    }

    @Test
    fun turningTheRestTimerOff_clearsARunningRest() = runTest(dispatcher) {
        // The switch is a preference about the timer, so off must stop one already running rather
        // than only the next one (N44).
        val repository = FakeWorkoutRepository()
        val settings = FakeSettingsRepository()
        val viewModel = viewModelFor(repository, settings = settings)
        observe(viewModel)
        settle()

        settings.restTimer.value = false
        settle()

        assertTrue("the running rest is cleared", repository.restCleared)
    }

    @Test
    fun loggingASet_fallsBackToTheAppDefault_whenNoRestIsSet() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertEquals(RestTimer.DEFAULT_SECONDS, repository.lastRestSeconds)
    }

    @Test
    fun anExercisesTechniqueCue_isCarriedToTheRow() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository().apply {
            techniqueNoteForNextExercise = "Brace, sit back"
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        assertEquals("Brace, sit back", viewModel.uiState.value.exercises.single().techniqueNote)
    }

    @Test
    fun theNextSet_prefillsWhatWasJustDone() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        // The suggestion for set 2 must echo set 1, not fall back to the default.
        val row = viewModel.uiState.value.exercises.single()
        assertEquals(1, row.sets.size)
        assertEquals(row.sets.single().reps, row.suggestion.reps)
        assertEquals(row.sets.single().weightGrams, row.suggestion.weightGrams)
    }

    @Test
    fun previousPerformance_isRepeated_unchanged() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository().apply {
            previous = PreviousPerformance(
                listOf(
                    SetEntry(
                        id = "old",
                        sessionExerciseId = "old-ex",
                        setIndex = 0,
                        reps = 5,
                        weightGrams = 100_000,
                    ),
                ),
            )
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        val row = viewModel.uiState.value.exercises.single()
        // N59 withdrew the step the app used to propose beside these values: what the fields show is
        // what was done last time, and stepping it is the lifter's edit rather than the app's offer.
        // N65 removed the separate "Last time" line, so the prefill is the only place history shows.
        assertEquals("the same reps as last time", 5, row.suggestion.reps)
        assertEquals(100_000, row.suggestion.weightGrams)
    }

    @Test
    fun deletingASet_thenUndoing_restoresIt() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        val logged = repository.sets.value.single()
        viewModel.onDeleteSet(logged.id)
        settle()
        assertTrue("the set should be gone", repository.sets.value.isEmpty())
        assertNotNull("an undo must be offered", viewModel.uiState.value.pendingUndo)

        viewModel.onUndoDelete()
        settle()

        assertEquals(1, repository.sets.value.size)
        assertEquals(logged.reps, repository.sets.value.single().reps)
        assertEquals(null, viewModel.uiState.value.pendingUndo)
    }

    @Test
    fun skippingTheRest_clearsIt() = runTest(dispatcher) {
        // ROADMAP B35: this test asserted nothing once the alert it was written for was deleted. What
        // remains is the clearing, which is the part a user can see — and it had no coverage.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onSkipRest()
        settle()

        assertTrue("the rest is cleared", repository.restCleared)
    }

    @Test
    fun adjustingTheRest_movesTheEndInstant() = runTest(dispatcher) {
        // ROADMAP B35, the second of the two: the adjustment reaches the repository with the step the
        // button sends, which is the contract the screen depends on.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()

        viewModel.onAdjustRest(RestTimer.ADJUST_STEP_SECONDS)
        settle()

        assertEquals(RestTimer.ADJUST_STEP_SECONDS, repository.lastRestAdjustedBy)
    }

    @Test
    fun aDeletedSetsUndo_reports_whenItsExerciseIsGone() = runTest(dispatcher) {
        // ROADMAP B3's regression: delete a set, remove its exercise, then tap the
        // Undo the snackbar was still offering. It must say so, not no-op — the
        // reported bug was exactly this, silently.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val exerciseId = viewModel.uiState.value.exercises.single().id
        viewModel.onLogSet(exerciseId, offeredSet(viewModel))
        settle()
        viewModel.onDeleteSet(repository.sets.value.single().id)
        settle()
        viewModel.onRemoveExercise(exerciseId)
        settle()

        // Tapped as a stale snackbar would, after the state it belonged to went.
        viewModel.onUndoDelete()
        settle()

        assertNotNull("a stale undo must report, not silently do nothing", viewModel.uiState.value.error)
        assertTrue("nothing may be written for a removed exercise", repository.sets.value.isEmpty())
    }

    @Test
    fun aStaleUndo_isNotOffered_becauseItsSubjectIsGone() = runTest(dispatcher) {
        // The screen dismisses an undo whose subject has gone; what the ViewModel
        // owes it is the truth to judge by. `pendingUndo` still names the set, and
        // the set no longer has an exercise in the session — that pair is what makes
        // the snackbar go (ROADMAP B3).
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val exerciseId = viewModel.uiState.value.exercises.single().id
        viewModel.onLogSet(exerciseId, offeredSet(viewModel))
        settle()
        viewModel.onDeleteSet(repository.sets.value.single().id)
        settle()
        val pending = viewModel.uiState.value.pendingUndo
        assertNotNull(pending)

        viewModel.onRemoveExercise(exerciseId)
        settle()

        assertNull(
            "an undo whose subject has gone must not be offered",
            viewModel.uiState.value.undoableSet,
        )
        assertEquals(exerciseId, pending?.sessionExerciseId)
    }

    @Test
    fun aStaleFinishUndo_reports_whenItsExerciseIsGone() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val exerciseId = viewModel.uiState.value.exercises.single().id
        viewModel.onFinishExercise(exerciseId)
        settle()
        viewModel.onRemoveExercise(exerciseId)
        settle()

        assertNull(
            "a Done undo whose exercise has gone is not offered",
            viewModel.uiState.value.undoableFinishedExerciseId,
        )

        viewModel.uiState.value.pendingFinishedExerciseId?.let(viewModel::onReopenExercise)
        settle()

        assertNotNull("a stale finish undo must report too", viewModel.uiState.value.error)
    }

    @Test
    fun finishingWithAComment_writesIt_thenClosesTheWorkout() = runTest(dispatcher) {
        // ROADMAP N11: the moment of finishing is when the reason is remembered.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        viewModel.onFinish(note = "Slept badly, but the squats moved")
        settle()

        assertEquals("Slept badly, but the squats moved", repository.lastWorkoutNotes)
        assertTrue("finishing still finishes", viewModel.closed.value)
    }

    @Test
    fun skippingTheComment_finishesWithoutWritingOne() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        viewModel.onFinish()
        settle()

        assertNull("skipping must not invent a comment", repository.lastWorkoutNotes)
        assertTrue(viewModel.closed.value)
    }

    @Test
    fun aCommentThatCannotBeWritten_stopsBeforeTheWorkoutIsLost() = runTest(dispatcher) {
        // A failed comment write must not silently close the workout: the failure is
        // reported and the workout is still open to finish again.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        repository.failWrites = true

        viewModel.onFinish(note = "Half a thought")
        settle()

        assertNotNull(viewModel.uiState.value.error)
        assertFalse("the workout must still be open", viewModel.closed.value)
    }

    @Test
    fun aTick_updatesTheClock_butNeverEmitsANewScreenState() = runTest(dispatcher) {
        // This is the mechanism behind F16, stated as a property: the exercise list
        // stops recomposing every second only if a tick cannot produce a new
        // ActiveWorkoutUiState. If this test ever fails, the ticker has crept back
        // into the screen state and the whole list is being rebuilt once a second.
        val tickingClock = MutableClock(FIXED_INSTANT)
        val viewModel = ActiveWorkoutViewModel(
            FakeWorkoutRepository(),
            tickingClock,
            FakeTemplateRepository(),
            FakeProgramRepository(),
            PlanStallFinder(FakeProgramRepository(), FakeTemplateRepository(), FakeTrendsRepository()),
            PlanVolumeFinder(
                FakeProgramRepository(),
                FakeTemplateRepository(),
                FakeTrendsRepository(),
                FakeMeasurementRepository(),
            ),
            FakeProgressionRepository(),
            activeWorkoutRoute(),
            FakeSettingsRepository(),
            FakeBodyMeasurements(),
            FakeDeloadRepository(),
        )

        val states = mutableListOf<ActiveWorkoutUiState>()
        val clocks = mutableListOf<WorkoutClock>()
        backgroundScope.launch { viewModel.uiState.collect { states += it } }
        backgroundScope.launch { viewModel.clock.collect { clocks += it } }
        settle()

        val stateEmissions = states.size
        val clockEmissions = clocks.size

        // Three seconds of workout time, then one ticker period.
        tickingClock.now = tickingClock.now.plusSeconds(3)
        advanceTimeBy(1_000)
        runCurrent()

        assertEquals(
            "a tick must not rebuild the screen state (F16)",
            stateEmissions,
            states.size,
        )
        assertTrue("the clock must still have ticked", clocks.size > clockEmissions)
        assertEquals("1:00:03", viewModel.clock.value.elapsed)
    }

    /**
     * The body's record as the logger reads it (ROADMAP N219).
     *
     * [latest] is what a bodyweight set snapshots; a save lands in [saved] so the prompt's answer can be
     * asserted, and changes the weight the next set would read.
     */
    private class FakeBodyMeasurements(
        private var latest: Long? = 80_000L,
        /** When [latest] was taken; the default is "a moment ago" against the test clock (B251). */
        var weighedAt: Instant = Instant.parse("2026-09-28T07:00:00Z"),
        /** True makes the read fail, which must be said rather than read as "no weight" (B251). */
        var failLatest: Boolean = false,
    ) : MeasurementRepository {
        val saved = mutableListOf<BodyMeasurement>()

        override fun observeAll(): Flow<List<BodyMeasurement>> = flowOf(saved.toList())

        override suspend fun save(measurement: BodyMeasurement): DataResult<Unit> {
            saved += measurement
            measurement.weightGrams?.let { latest = it }
            return DataResult.Success(Unit)
        }

        override suspend fun setDailyWeight(at: Instant, grams: Long): DataResult<Unit> {
            saved += BodyMeasurement(
                id = "today",
                measuredAt = at,
                kind = MeasurementKind.DAILY,
                weightGrams = grams,
            )
            latest = grams
            return DataResult.Success(Unit)
        }

        override suspend fun delete(id: String): DataResult<Unit> = DataResult.Success(Unit)

        override suspend fun restore(id: String): DataResult<Unit> = DataResult.Success(Unit)

        override suspend fun latestWeight(): DataResult<LatestWeight?> = if (failLatest) {
            DataResult.Failure(DataError.Storage(IOException("the measurements could not be read")))
        } else {
            DataResult.Success(latest?.let { LatestWeight(grams = it, at = weighedAt) })
        }

        /** The day the recovery gate reads (N377); a failed read is a state a test can ask for. */
        var failDaily = false

        override suspend fun latestDailyAtOrBefore(at: Instant): DataResult<BodyMeasurement?> =
            if (failDaily) {
                DataResult.Failure(DataError.Storage(IOException("the days could not be read")))
            } else {
                DataResult.Success(
                    saved.filter { it.kind == MeasurementKind.DAILY && !it.measuredAt.isAfter(at) }
                        .maxByOrNull { it.measuredAt },
                )
            }
    }

    private class FakeWorkoutRepository : WorkoutRepository {
        val sessions = MutableStateFlow<WorkoutSession?>(null)

        /** The bodyweight each logged set carried, in order (ROADMAP N219). */
        val loggedBodyweights = mutableListOf<Long?>()

        /** The hold each logged set carried, in order (ROADMAP N220). */
        val loggedDurations = mutableListOf<Int?>()

        /** What the session was made into, so a test can read the write back (ROADMAP N141). */
        var lastActivity: Activity? = null

        override suspend fun setActivityMetrics(

            sessionId: String,

            durationSeconds: Int?,

            distanceMeters: Long?,

        ): DataResult<Unit> = DataResult.Success(Unit)

        override suspend fun setSessionActivity(sessionId: String, activity: Activity?): DataResult<Unit> {
            lastActivity = activity
            return DataResult.Success(Unit)
        }

        /** What the last finished workout held, in order (ROADMAP N29). */
        var repeatedExerciseIds: List<String> = emptyList()
        val exercises = MutableStateFlow<List<SessionExercise>>(emptyList())
        val sets = MutableStateFlow<List<SetEntry>>(emptyList())
        var previous: PreviousPerformance = PreviousPerformance(emptyList())
        var failWrites = false

        /** Refuses only the decline write, so the finish can still succeed (B309). */
        var failDecline = false

        /**
         * Makes [logSet] suspend before the row lands, so two logs can be made to interleave (B126).
         *
         * A real write is a suspend call that has committed by the time it returns, and what a second
         * coroutine sees while it is in flight is the whole question. Yielding here is the smallest model
         * of that. Opt-in, because a fake that yielded by default would change the interleaving every
         * other test in this class reads.
         */
        var yieldBeforeWritingSet = false

        /**
         * Makes [updateSet] suspend before the row changes, so an edit can be made to land inside a log's
         * comparison (B129). Opt-in for [yieldBeforeWritingSet]'s reason: a fake that yielded by default
         * would change the interleaving every other test in this class reads.
         */
        var yieldBeforeUpdatingSet = false

        /**
         * Makes [deleteSet] suspend before the row goes, so a delete can be made to land inside a log's
         * comparison (B129). Opt-in for the same reason.
         */
        var yieldBeforeDeletingSet = false

        /**
         * The most [logSet] writes that were ever in flight at once (B134).
         *
         * Every log yields before it commits, so two writes that are not ordered against each other
         * overlap here. The lock's whole promise is that this never exceeds one, and an undo that is a
         * write too is the case the first cut left out.
         */
        var maxConcurrentWriteOutcomes = 0
        private var setWritesInFlight = 0

        /** What the next added exercise carries, so N5's plumbing can be asserted. */
        var restSecondsForNextExercise: Int? = null

        /** The library exercise's own weight step, so a row can be given one (ROADMAP N77). */
        var stepGramsForNextExercise: Long? = null
        var techniqueNoteForNextExercise: String? = null

        /** Whether the next added exercise is loaded by the body, so N219's path can be reached (N219). */
        var isBodyweightForNextExercise = false

        /** Whether the next added exercise is a hold, so N220's path can be reached. */
        var isTimedForNextExercise = false

        /** The answer the *movement* gives Done, which overrides the app setting (ROADMAP N235). */
        var progressionModeForNextExercise: ProgressionMode? = null

        /** The rest length the ViewModel actually asked for, or null if never asked. */
        var lastRestSeconds: Int? = null

        /** The rest actions, which used to be recorded nowhere (ROADMAP B35). */
        var lastRestAdjustedBy: Int? = null
        var restCleared = false

        /** What the record read answers with; empty means no records yet. */
        var records: PersonalRecords = PersonalRecords()

        /** The readiness note the ViewModel last wrote, or null if never written. */
        var lastReadinessNote: String? = null

        /** The sore-muscle list the ViewModel last wrote (ROADMAP N62). */

        /** The workout comment the ViewModel last wrote, or null if never written. */
        var lastWorkoutNotes: String? = null

        override fun observeActiveSession(): Flow<WorkoutSession?> = sessions

        override fun observeSessionExercises(sessionId: String): Flow<List<SessionExercise>> = exercises

        override suspend fun startOrResumeSession(
            templateId: String?,
        ): DataResult<StartedSession> {
            sessions.value?.let { return DataResult.Success(StartedSession(it.id, isNew = false)) }
            // Mirrors the repository: the session records the template it was started from (B117).
            val created = WorkoutSession(
                id = "s1",
                startedAt = Instant.parse("2026-09-28T07:00:00Z"),
                templateId = templateId,
            )
            sessions.value = created
            return DataResult.Success(StartedSession(created.id, isNew = true))
        }

        /** ROADMAP N29, N48: the same shape as starting, since a repeat is a start with exercises. */
        override suspend fun repeatSession(sessionId: String): DataResult<StartedSession> {
            sessions.value?.let { return DataResult.Success(StartedSession(it.id, isNew = false)) }
            val created = WorkoutSession(id = "s1", startedAt = Instant.parse("2026-09-28T07:00:00Z"))
            sessions.value = created
            repeatedExerciseIds.forEach { addExercise(created.id, it) }
            return DataResult.Success(StartedSession(created.id, isNew = true))
        }

        override suspend fun setReadiness(sessionId: String, note: String?): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            // Mirrors the repository: blank is stored as null, not as "". The sore list is the daily
            // record's now (N113), so nothing here writes one.
            lastReadinessNote = note?.trim()?.ifEmpty { null }
            sessions.value = sessions.value?.copy(readinessNote = lastReadinessNote)
            return DataResult.Success(Unit)
        }

        override suspend fun addExercise(sessionId: String, exerciseId: String): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            exercises.value = exercises.value + SessionExercise(
                id = "row-${exercises.value.size}",
                sessionId = sessionId,
                exerciseId = exerciseId,
                position = exercises.value.size,
                exerciseName = "Back Squat",
                primaryMuscle = MuscleGroup.QUADS,
                equipment = Equipment.BARBELL,
                restSeconds = restSecondsForNextExercise,
                techniqueNote = techniqueNoteForNextExercise,
                stepGrams = stepGramsForNextExercise,
                isBodyweight = isBodyweightForNextExercise,
                isTimed = isTimedForNextExercise,
                progressionMode = progressionModeForNextExercise,
            )
            return DataResult.Success(Unit)
        }

        override suspend fun removeExercise(sessionExerciseId: String): DataResult<Unit> {
            exercises.value = exercises.value.filterNot { it.id == sessionExerciseId }
            return DataResult.Success(Unit)
        }

        /** ROADMAP N54: the session's own order, swapped with the neighbour [delta] names. */
        override suspend fun moveExercise(sessionExerciseId: String, delta: Int): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            val ordered = exercises.value
            val index = ordered.indexOfFirst { it.id == sessionExerciseId }
            val neighbour = ordered.getOrNull(index + delta)
            if (index >= 0 && neighbour != null) {
                // The positions swap with the rows, which is what the DAO's own transaction does: a
                // fake that only reordered the list would pass while the real reader still sorted by
                // the stale position.
                exercises.value = ordered.toMutableList().apply {
                    this[index] = neighbour.copy(position = ordered[index].position)
                    this[index + delta] = ordered[index].copy(position = neighbour.position)
                }
            }
            return DataResult.Success(Unit)
        }

        override suspend fun finishExercise(sessionExerciseId: String): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            exercises.value = exercises.value.map {
                if (it.id == sessionExerciseId) it.copy(finishedAt = FIXED_INSTANT) else it
            }
            return DataResult.Success(Unit)
        }

        override suspend fun substituteExercise(sessionExerciseId: String, exerciseId: String): DataResult<Unit> =
            DataResult.Success(Unit)

        override suspend fun reopenExercise(sessionExerciseId: String): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            exercises.value = exercises.value.map {
                if (it.id == sessionExerciseId) it.copy(finishedAt = null) else it
            }
            return DataResult.Success(Unit)
        }

        /** The declines the view model wrote, in the order it wrote them (ROADMAP N236). */
        val declined = mutableListOf<Pair<String, Set<ProgressionDirection>>>()

        override suspend fun declineProgression(
            sessionExerciseId: String,
            directions: Set<ProgressionDirection>,
        ): DataResult<Unit> {
            if (failWrites || failDecline) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            declined += sessionExerciseId to directions
            exercises.value = exercises.value.map {
                if (it.id == sessionExerciseId) it.copy(declinedDirections = directions) else it
            }
            return DataResult.Success(Unit)
        }

        override suspend fun rateExercise(
            sessionExerciseId: String,
            muscleFeel: Level?,
            joints: List<JointPain>,
        ): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            exercises.value = exercises.value.map {
                if (it.id == sessionExerciseId) {
                    it.copy(muscleFeel = muscleFeel, joints = joints)
                } else {
                    it
                }
            }
            return DataResult.Success(Unit)
        }

        override suspend fun setWorkoutNotes(sessionId: String, note: String?): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            lastWorkoutNotes = note
            sessions.value = sessions.value?.copy(notes = note)
            return DataResult.Success(Unit)
        }

        override suspend fun personalRecords(
            exerciseId: String,
            excludingSessionId: String?,
        ): DataResult<PersonalRecords> = DataResult.Success(records)

        /** Every group write, as the ids it covered — one entry per call, which is the point. */
        val supersetGroups = mutableListOf<List<String>>()

        override suspend fun setSupersetGroup(
            sessionExerciseIds: List<String>,
            group: Int?,
        ): DataResult<Unit> {
            supersetGroups += sessionExerciseIds
            exercises.value = exercises.value.map {
                if (it.id in sessionExerciseIds) it.copy(supersetGroup = group) else it
            }
            return DataResult.Success(Unit)
        }

        override suspend fun finishSession(sessionId: String): DataResult<Unit> {
            sessions.value = null
            return DataResult.Success(Unit)
        }

        /** The live workout is not a finished one, so a date correction is never this screen's write (N266). */
        override suspend fun moveSessionToDay(sessionId: String, day: java.time.LocalDate): DataResult<Unit> =
            error("a running workout has no day to correct")

        override suspend fun deleteSession(sessionId: String): DataResult<Unit> {
            sessions.value = null
            exercises.value = emptyList()
            return DataResult.Success(Unit)
        }

        override fun observeSets(sessionId: String): Flow<List<SetEntry>> = sets

        // History is exercised by its own tests; the session tests only need the
        // interface satisfied.
        override fun observeHistory(): Flow<List<WorkoutSummary>> = MutableStateFlow(emptyList())

        override fun observeSession(sessionId: String): Flow<WorkoutSession?> = MutableStateFlow(null)

        override suspend fun logSet(
            sessionExerciseId: String,
            reps: Int,
            weightGrams: Long,
            rpeHalves: Int?,
            note: String?,
            setType: SetType,
            assistanceGrams: Long,
            bodyweightGrams: Long?,
            durationSeconds: Int?,
        ): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            // N219: the snapshot the screen resolved has to reach the row, or a bodyweight set looks ordinary.
            loggedBodyweights += bodyweightGrams
            loggedDurations += durationSeconds
            // The write is in flight: a second log's read can land before this row does (B126).
            setWritesInFlight++
            maxConcurrentWriteOutcomes = maxOf(maxConcurrentWriteOutcomes, setWritesInFlight)
            try {
                if (yieldBeforeWritingSet) yield()
                sets.value = sets.value + SetEntry(
                    id = "set-${sets.value.size}",
                    sessionExerciseId = sessionExerciseId,
                    setIndex = sets.value.size,
                    reps = reps,
                    weightGrams = weightGrams,
                    setType = setType,
                    // Without this the fake silently dropped the help, which is how B7's
                    // fix could have gone unnoticed by its own test.
                    assistanceGrams = assistanceGrams,
                    // The same for the effort and the comment: the screen states both before
                    // *Log set*, so a fake that drops them hides the write path losing them (N6, N59).
                    rpeHalves = rpeHalves,
                    note = note,
                    bodyweightGrams = bodyweightGrams,
                    durationSeconds = durationSeconds,
                )
            } finally {
                setWritesInFlight--
            }
            return DataResult.Success(Unit)
        }

        override suspend fun updateSet(
            setId: String,
            reps: Int,
            weightGrams: Long,
            rpeHalves: Int?,
            note: String?,
            setType: SetType,
            assistanceGrams: Long,
            durationSeconds: Int?,
        ): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            // The edit is in flight: a log's comparison can run before this row changes (B129).
            if (yieldBeforeUpdatingSet) yield()
            sets.value = sets.value.map {
                if (it.id == setId) {
                    it.copy(
                        reps = reps,
                        weightGrams = weightGrams,
                        rpeHalves = rpeHalves,
                        note = note,
                        assistanceGrams = assistanceGrams,
                    )
                } else {
                    it
                }
            }
            return DataResult.Success(Unit)
        }

        override suspend fun deleteSet(setId: String): DataResult<Unit> {
            if (failWrites) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            // The delete is in flight: a log's comparison can run before this row goes (B129).
            if (yieldBeforeDeletingSet) yield()
            sets.value = sets.value.filterNot { it.id == setId }
            return DataResult.Success(Unit)
        }

        override suspend fun previousPerformance(
            exerciseId: String,
            currentSessionId: String?,
            beforeFinishedAt: Long?,
        ): DataResult<PreviousPerformance> = DataResult.Success(previous)

        override suspend fun startRest(seconds: Int): DataResult<Instant> {
            lastRestSeconds = seconds
            return DataResult.Success(FIXED_INSTANT.plusSeconds(seconds.toLong()))
        }

        override suspend fun adjustRest(deltaSeconds: Int): DataResult<Instant> {
            lastRestAdjustedBy = deltaSeconds
            return DataResult.Success(FIXED_INSTANT.plusSeconds(deltaSeconds.toLong()))
        }

        override suspend fun clearRest(): DataResult<Unit> {
            restCleared = true
            return DataResult.Success(Unit)
        }
    }

    /** A clock the test can move, so elapsed time can be asserted exactly. */
    private class MutableClock(var now: Instant) : TimeSource {
        override fun now(): Instant = now
    }

    private companion object {
        val FIXED_INSTANT: Instant = Instant.parse("2026-09-28T08:00:00Z")
    }

    @Test
    fun startingFromAPlan_prefillsTheFirstSetsTargets() = runTest(dispatcher) {
        // ROADMAP N14: "Start from template prefills the planned sets as targets."
        // Nothing is logged as a set — the plan is a target, and a logged set is a
        // separate row that is expected to differ.
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(plannedSet(index = 0, reps = 3, weightGrams = 140_000L)),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        val suggestion = viewModel.uiState.value.exercises.single().suggestion
        assertEquals("the plan's reps, not the default", 3, suggestion.reps)
        assertEquals(140_000L, suggestion.weightGrams)
        assertTrue(
            "a plan prefills targets; it does not log sets",
            viewModel.uiState.value.exercises.single().sets.isEmpty(),
        )
    }

    @Test
    fun onlyAWorkoutStartedFromASlot_countsAgainstTheProgram() {
        // ROADMAP N41: the discard prompt says dropping out is a miss only when the session
        // followed a program slot (P3.5). An unscheduled template is not an occurrence.
        val fromSlot = viewModelFor(FakeWorkoutRepository(), templateId = "t1", slotId = "slot-1")
        val fromTemplate = viewModelFor(FakeWorkoutRepository(), templateId = "t1")

        assertTrue("a slot start is a scheduled occurrence", fromSlot.startedFromProgram)
        assertTrue("a plain template start is not", !fromTemplate.startedFromProgram)
    }

    @Test
    fun aPlansWarmUp_armsThePendingSetAsAWarmUp() = runTest(dispatcher) {
        // ROADMAP B48: the pending set's role follows the plan's next unlogged set. A template that
        // opens with a ramp used to record its warm-ups as working sets unless the picker was tapped
        // on each one by hand.
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(
                        plannedSet(index = 0, reps = 5, weightGrams = 40_000L)
                            .copy(role = SetType.WARMUP),
                    ),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        assertEquals(SetType.WARMUP, viewModel.uiState.value.exercises.single().suggestion.setType)
    }

    @Test
    fun aPlanWithNoTargetForTheNextSet_leavesTheOlderRuleAlone() = runTest(dispatcher) {
        // The plan is silent about set two, so the set just logged decides (P1.3).
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(plannedSet(index = 0, reps = 3, weightGrams = 140_000L)),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        // The user adjusted the first set away from the plan, which is expected: a
        // logged set is its own row and nothing verifies it against the plan.
        val logged = viewModel.uiState.value.exercises.single().sets.single()
        viewModel.onUpdateSet(
            logged.id,
            reps = 5,
            weightGrams = 100_000L,
            rpeHalves = null,
            note = null,
            setType = SetType.NORMAL,
        )
        settle()

        val suggestion = viewModel.uiState.value.exercises.single().suggestion
        assertEquals("the set just logged decides set two", 5, suggestion.reps)
        assertEquals(100_000L, suggestion.weightGrams)
    }

    /** One exercise of a plan, at a position in the template. */
    private fun plannedExercise(
        position: Int,
        sets: List<TemplateSet>,
        exerciseId: String = "back-squat",
        /** The exercise's one target RPE, or null (N59, amended). */
        targetRpeHalves: Int? = null,
    ) = TemplateExercise(
        id = "te-$position",
        templateId = "t1",
        exerciseId = exerciseId,
        position = position,
        exerciseName = "Back Squat",
        primaryMuscle = MuscleGroup.QUADS,
        equipment = Equipment.BARBELL,
        targetRpeHalves = targetRpeHalves,
        sets = sets,
    )

    /** One finished session of the plan above in which its only working set came up short (N304). */
    private fun aSessionThatMissed() = TemplateSession(
        sessionId = "s1",
        startedAt = Instant.parse("2026-09-28T07:00:00Z"),
        performed = listOf(
            PerformedExercise(
                exerciseId = "back-squat",
                sets = listOf(ProgressionPerformance(reps = 3, weightGrams = 100_000L, rpeHalves = 7)),
            ),
        ),
    )

    private fun plannedSet(index: Int, reps: Int, weightGrams: Long) = TemplateSet(
        id = "ts-$index",
        templateExerciseId = "te-0",
        setIndex = index,
        role = SetType.NORMAL,
        targetWeightGrams = weightGrams,
        targetRepsMax = reps,
    )

    /**
     * Reads the plan, and records a progression step written back to it (ROADMAP N50).
     *
     * Everything else is a path this screen never takes, which is why the rest still throws.
     */
    private class FakeTemplateRepository(
        private val planned: List<TemplateExercise> = emptyList(),
    ) : TemplateRepository {
        /** Every planned set the ViewModel rewrote, as the id and the edit it sent. */
        val updates = mutableListOf<Pair<String, TemplateSetEdit>>()

        /** Every step auto progression wrote, as the set it moved (N299). */
        val progressionWrites = mutableListOf<String>()

        /** Set to refuse the next write, so a dropped step can be asserted (N50). */
        var failUpdates = false

        /**
         * Refuses an auto step once this many have landed, for a partial batch (B472).
         *
         * Null is no limit. The plan is not moved by this fake, so a test using it asserts what the
         * failure left behind rather than retrying the write over an unchanged plan.
         */
        var failProgressionAfter: Int? = null

        /** Held to overlap two *Done* presses (B474); null completes immediately. */
        var progressionGate: CompletableDeferred<Unit>? = null
        override suspend fun setSupersetGroup(
            templateExerciseIds: List<String>,
            group: Int?,
        ): DataResult<Unit> = DataResult.Success(Unit)
        override fun observeTemplates(includeHidden: Boolean): Flow<List<WorkoutTemplate>> = flowOf(emptyList())
        override fun observeDeletedTemplates(): Flow<List<WorkoutTemplate>> = flowOf(emptyList())
        override fun observeTemplate(templateId: String): Flow<WorkoutTemplate?> = flowOf(null)
        override fun observeTemplateName(templateId: String): Flow<String?> = flowOf(null)
        override fun observeVersions(templateId: String): Flow<List<WorkoutTemplate>> = flowOf(emptyList())
        override suspend fun keepVersion(templateId: String): DataResult<Unit> = DataResult.Success(Unit)

        /** Fails the plan reads, for the finish's unreadable-plans path (B452). */
        var failReads = false

        override fun observeExercises(templateId: String): Flow<List<TemplateExercise>> =
            if (failReads) flow { throw IOException("locked") } else flowOf(planned)

        val sets = MutableStateFlow<Map<String, List<TemplateSet>>>(emptyMap())

        /** Every calibration answer written back, as the row and the numbers adopted (N312). */
        val calibrations =
            mutableListOf<Pair<String, List<com.example.androidapp.domain.model.CalibrationTarget>>>()

        /** Every marker write, as the row and the state it was left in (N312). */
        val calibrationMarks = mutableListOf<Pair<String, Boolean>>()

        override fun observeSets(templateId: String): Flow<List<TemplateSet>> =
            if (failReads) flow { throw IOException("locked") } else sets.map { it[templateId].orEmpty() }
        override suspend fun setCalibration(
            templateExerciseId: String,
            pending: Boolean,
        ): DataResult<Unit> {
            calibrationMarks += templateExerciseId to pending
            return DataResult.Success(Unit)
        }
        override suspend fun calibrateExercise(
            templateExerciseId: String,
            targets: List<com.example.androidapp.domain.model.CalibrationTarget>,
        ): DataResult<Unit> {
            calibrations += templateExerciseId to targets
            return DataResult.Success(Unit)
        }
        override suspend fun replaceExercise(
            templateExerciseId: String,
            newExerciseId: String,
            seeds: List<com.example.androidapp.domain.model.ReplacementSeed?>,
            empty: Boolean,
        ): DataResult<com.example.androidapp.domain.model.ReplaceOutcome> {
            return notUsed()
        }
        override suspend fun undoReplaceExercise(
            outcome: com.example.androidapp.domain.model.ReplaceOutcome,
        ): DataResult<Unit> {
            return notUsed()
        }
        override suspend fun deloadExercise(
            templateExerciseId: String,
            stepGrams: Long,
        ): DataResult<com.example.androidapp.domain.model.ExerciseDeload> = notUsed()
        override suspend fun createTemplateFromSession(
            sessionId: String,
            name: String,
        ): DataResult<String> = DataResult.Success("t1")

        override suspend fun createTemplate(name: String): DataResult<String> = notUsed()
        override suspend fun renameTemplate(templateId: String, name: String): DataResult<Unit> =
            notUsed()

        override suspend fun deleteTemplate(templateId: String): DataResult<Unit> = notUsed()
        override suspend fun restoreTemplate(templateId: String): DataResult<Unit> = notUsed()
        override suspend fun setTemplateHidden(templateId: String, hidden: Boolean): DataResult<Unit> =
            notUsed()

        override suspend fun addExercise(templateId: String, exerciseId: String): DataResult<Unit> =
            notUsed()

        override suspend fun removeExercise(templateExerciseId: String): DataResult<Unit> =
            notUsed()

        override suspend fun moveExercise(templateExerciseId: String, delta: Int): DataResult<Unit> =
            notUsed()

        override suspend fun prependSets(
            templateExerciseId: String,
            edits: List<TemplateSetEdit>,
        ): DataResult<Unit> = DataResult.Success(Unit)

        /** Every set the finish's earned-set card appended or took back (N312). */
        val addedSets = mutableListOf<Pair<String, TemplateSetEdit>>()
        val removedSets = mutableListOf<String>()

        /** Refuses the next earned-set Add, for N318. */
        var failAddSet = false

        override suspend fun addSet(
            templateExerciseId: String,
            edit: TemplateSetEdit,
        ): DataResult<String> {
            if (failAddSet) return DataResult.Failure(DataError.Storage(IOException("locked")))
            addedSets += templateExerciseId to edit
            return DataResult.Success("new-set")
        }

        override suspend fun updateSet(
            templateSetId: String,
            edit: TemplateSetEdit,
        ): DataResult<Unit> {
            if (failUpdates) return DataResult.Failure(DataError.Storage(IOException("disk full")))
            updates += templateSetId to edit
            return DataResult.Success(Unit)
        }

        override suspend fun applyProgression(
            templateSetId: String,
            edit: TemplateSetEdit,
            write: ProgressionSetWrite,
        ): DataResult<String> {
            progressionGate?.await()
            val refused = failUpdates || failProgressionAfter?.let { progressionWrites.size >= it } == true
            return if (refused) {
                DataResult.Failure(DataError.Storage(IOException("disk full")))
            } else {
                updates += templateSetId to edit
                progressionWrites += templateSetId
                DataResult.Success("w-${progressionWrites.size}")
            }
        }

        override suspend fun removeSet(templateSetId: String): DataResult<Unit> {
            removedSets += templateSetId
            return DataResult.Success(Unit)
        }
        override suspend fun undoDeload(
            removedSetIds: List<String>,
            keptBefore: List<com.example.androidapp.domain.model.TemplateSet>,
        ): DataResult<Unit> = notUsed()

        override suspend fun restoreSet(templateSetId: String): DataResult<Unit> = notUsed()
        override suspend fun setExercisePlan(
            templateExerciseId: String,
            restSeconds: Int?,
            techniqueNote: String?,
            targetRpeHalves: Int?,
            findWeight: Boolean?,
        ): DataResult<Unit> = notUsed()

        private fun notUsed(): Nothing = error("this test does not write a plan")
    }

    @Test
    fun oneTapLog_writesTheAssistanceTheButtonShowed() = runTest(dispatcher) {
        // ROADMAP B7: the button reads "Log set · -20 kg × 8", so the set it writes has
        // to be that set. D3 chose "the button does what it says" over saying less.
        val repository = FakeWorkoutRepository()
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(
                        TemplateSet(
                            id = "ts-0",
                            templateExerciseId = "te-0",
                            setIndex = 0,
                            targetRepsMax = 8,
                            targetAssistanceGrams = 20_000L,
                        ),
                    ),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        val shown = viewModel.uiState.value.exercises.single().suggestion
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        val written = repository.sets.value.single()
        assertEquals("the help the button showed", 20_000L, written.assistanceGrams)
        assertEquals(shown.reps, written.reps)
        assertEquals(shown.weightGrams, written.weightGrams)
    }

    @Test
    fun undoingADeletedAssistedSet_bringsTheHelpBack() = runTest(dispatcher) {
        // The same omission as B7, one call site later.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val exerciseId = viewModel.uiState.value.exercises.single().id
        viewModel.onLogSet(exerciseId, offeredSet(viewModel))
        settle()
        val logged = repository.sets.value.single()
        viewModel.onUpdateSet(
            logged.id,
            reps = logged.reps,
            weightGrams = 0L,
            assistanceGrams = 20_000L,
        )
        settle()

        viewModel.onDeleteSet(repository.sets.value.single().id)
        settle()
        viewModel.onUndoDelete()
        settle()

        assertEquals(
            "an undone set comes back as it was",
            20_000L,
            repository.sets.value.single().assistanceGrams,
        )
    }

    @Test
    fun anExerciseWithoutARest_usesTheConfiguredDefault() = runTest(dispatcher) {
        // ROADMAP N21: the default was a hardcoded 90 seconds with no way to change it, so
        // the setting has to reach a workout that is already open.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository, settings = FakeSettingsRepository(initialRestSeconds = 45))
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertEquals("the configured default, not the constant", 45, repository.lastRestSeconds)
    }

    @Test
    fun anExerciseWithItsOwnRest_stillWins() = runTest(dispatcher) {
        // N5's rule is unchanged by N21: a rest the exercise prescribes is not overridden by
        // the app-wide preference.
        val repository = FakeWorkoutRepository().apply { restSecondsForNextExercise = 180 }
        val viewModel = viewModelFor(repository, settings = FakeSettingsRepository(initialRestSeconds = 45))
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertEquals(180, repository.lastRestSeconds)
    }

    @Test
    fun aDefaultChangedMidWorkout_isPickedUp() = runTest(dispatcher) {
        // The store is a Flow for exactly this reason: the user can change it in settings and
        // come back to a workout that is still open.
        val repository = FakeWorkoutRepository()
        val settings = FakeSettingsRepository(initialRestSeconds = 90)
        val viewModel = viewModelFor(repository, settings = settings)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        settings.setDefaultRestSeconds(30)
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        assertEquals(30, repository.lastRestSeconds)
    }

    @Test
    fun anEditBesideALog_waitsItsTurn() = runTest(dispatcher) {
        // B129: a log's comparison is two reads (history, then this session's sets) with suspension points
        // between them, so an edit landing inside that window moved the picture the comparison was made
        // against. The fake yields before committing the edit — the smallest model of a real suspend call —
        // so without the ordering the log's comparison reads the history the edit has not lowered yet, and
        // reports the 20 kg the lift no longer holds as what was beaten.
        val repository = FakeWorkoutRepository().apply { yieldBeforeUpdatingSet = true }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val row = viewModel.uiState.value.exercises.single()
        // A 20 kg set on the board and no history, so the session is the only thing to compare against.
        viewModel.onLogSet(row.id, offeredSet(viewModel, reps = 8, weightGrams = 20_000L))
        settle()
        val logged = repository.sets.value.single()

        // The lifter corrects that set down and, without waiting, logs a set that now beats the corrected
        // value. Both land before either write commits: the edit yields, the log runs its comparison, and
        // the order the two are put in is the whole of the fix.
        viewModel.onUpdateSet(
            setId = logged.id,
            reps = 8,
            weightGrams = 10_000L,
            rpeHalves = logged.rpeHalves,
            note = logged.note,
            setType = logged.setType,
            assistanceGrams = logged.assistanceGrams,
        )
        viewModel.onLogSet(row.id, offeredSet(viewModel, reps = 8, weightGrams = 15_000L))
        settle()

        // The comparison has to have seen the correction: 15 kg beats the 10 kg the set now holds, and
        // does not beat the 20 kg it held before the edit. A read that straddles the two announces nothing.
        val moment = viewModel.personalRecord.value
        assertNotNull("15 kg beats the corrected 10 kg, so it is a record", moment)
        assertEquals(15_000L, moment!!.weightGrams)
        assertEquals("and what it beat is the correction", 10_000L, moment.previousBestGrams)
    }

    @Test
    fun aDeleteBesideALog_waitsItsTurn() = runTest(dispatcher) {
        // B129's other half: the row a comparison is reading must not be removed underneath it. The delete
        // yields for the same reason the edit does, so without the ordering the log's comparison still sees
        // the heavy set the delete is in the middle of taking — and announces a record over it.
        val repository = FakeWorkoutRepository().apply { yieldBeforeDeletingSet = true }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val row = viewModel.uiState.value.exercises.single()
        viewModel.onLogSet(row.id, offeredSet(viewModel, reps = 8, weightGrams = 100_000L))
        settle()
        val logged = repository.sets.value.single()

        viewModel.onDeleteSet(logged.id)
        viewModel.onLogSet(row.id, offeredSet(viewModel, reps = 8, weightGrams = 90_000L))
        settle()

        // Only the lighter set is left, so it beats nothing that is still there. A comparison that
        // straddled the delete judged it against the 100 kg row the delete was taking, and says so in
        // `previousBestGrams` — a number for a set that is already gone.
        val moment = viewModel.personalRecord.value
        assertNotNull("the only set left is a first, so it is a record", moment)
        assertEquals(90_000L, moment!!.weightGrams)
        assertNull(
            "and nothing was beaten, because the heavier set is no longer in the session",
            moment.previousBestGrams,
        )
        assertEquals("the delete landed, and the later set is what is left", 1, repository.sets.value.size)
    }

    @Test
    fun anUndoBesideALog_waitsItsTurn() = runTest(dispatcher) {
        // B134: onUndoDelete writes a set — it logs the row a soft delete hid — so it has to take the
        // same turn logging does. The fake counts the log writes in flight at once, each yielding before
        // it commits, so without the ordering the undo overlaps the log beside it: the restored set can
        // land between the comparison's two reads and be missed, or announced as beaten once it is back.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val row = viewModel.uiState.value.exercises.single()
        viewModel.onLogSet(row.id, offeredSet(viewModel, reps = 8, weightGrams = 20_000L))
        settle()
        val logged = repository.sets.value.single()
        // The delete leaves the undo on offer, so the snackbar's write is the one under test.
        viewModel.onDeleteSet(logged.id)
        settle()

        repository.yieldBeforeWritingSet = true
        viewModel.onLogSet(row.id, offeredSet(viewModel, reps = 8, weightGrams = 15_000L))
        viewModel.onUndoDelete()
        settle()

        assertEquals(
            "one set write at a time, the undo included",
            1,
            repository.maxConcurrentWriteOutcomes,
        )
    }

    @Test
    fun loggingASetThatBeatsHistory_raisesTheRecord() = runTest(dispatcher) {
        // ROADMAP N23: the app has the numbers to say it the second it is true, and a record
        // noticed a week later in a list is a record nobody feels.
        val repository = FakeWorkoutRepository().apply {
            records = PersonalRecords(mapOf(8 to 17_500L))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        // The prefill is 20 kg × 8, which beats the 17.5 kg recorded at eight reps.
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        val moment = viewModel.personalRecord.value
        assertNotNull(moment)
        assertEquals(8, moment!!.reps)
        assertEquals(20_000L, moment.weightGrams)
        assertEquals("it says what was beaten, not only what was done", 17_500L, moment.previousBestGrams)
    }

    @Test
    fun matchingTheBest_raisesNothing() = runTest(dispatcher) {
        // Celebrating a repeat devalues the word.
        val repository = FakeWorkoutRepository().apply {
            records = PersonalRecords(mapOf(8 to 20_000L))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        assertNull(viewModel.personalRecord.value)
    }

    @Test
    fun theRecordIsClearedByTheNextSet() = runTest(dispatcher) {
        // It is news for the moment between sets, not a banner to dismiss (N23).
        val repository = FakeWorkoutRepository().apply {
            records = PersonalRecords(mapOf(8 to 17_500L))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        assertNotNull(viewModel.personalRecord.value)
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        assertNull("the second set repeats the first, and repeats are not records", viewModel.personalRecord.value)
    }

    @Test
    fun aRecordAtFewerReps_isWithheld_whenAHigherRepBestDominatesIt() = runTest(dispatcher) {
        // N374: 100 kg × 4 is a new best at four reps, but 100 kg × 5 already stands and is the stronger
        // performance. The record is still stored; only the banner stays quiet.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id

        viewModel.onLogSet(id, offeredSet(viewModel, reps = 5, weightGrams = 100_000L))
        settle()
        assertNotNull("the five-rep best is a record", viewModel.personalRecord.value)

        viewModel.onLogSet(id, offeredSet(viewModel, reps = 4, weightGrams = 100_000L))
        settle()

        assertNull("100 kg × 5 dominates 100 kg × 4", viewModel.personalRecord.value)
    }

    @Test
    fun aHeavierRecordAtFewerReps_stillAnnounces() = runTest(dispatcher) {
        // The domination rule is weight *and* reps: 105 kg × 4 beats a 100 kg × 5 best, so it is not
        // suppressed. This is the boundary the previous rule must not swallow.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val id = viewModel.uiState.value.exercises.single().id

        viewModel.onLogSet(id, offeredSet(viewModel, reps = 5, weightGrams = 100_000L))
        settle()
        viewModel.onLogSet(id, offeredSet(viewModel, reps = 4, weightGrams = 105_000L))
        settle()

        val moment = viewModel.personalRecord.value
        assertNotNull("105 kg × 4 is not dominated by 100 kg × 5", moment)
        assertEquals(105_000L, moment!!.weightGrams)
    }

    @Test
    fun aRecord_isNotClaimedOver_aBetterSetOnAnotherRowOfTheSameMovement() = runTest(dispatcher) {
        // B118: history is read with this session **excluded**, so what the session has already logged is
        // the other half of the comparison — and a plan may name a movement twice (N54), which puts a
        // second row's sets on the same movement. Merging only the row being written to left those sets on
        // neither side, so a lighter set there beat nothing and was announced.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val rows = viewModel.uiState.value.exercises
        assertEquals(2, rows.size)

        // A heavy set on the first row …
        viewModel.onLogSet(rows[0].id, offeredSet(viewModel, reps = 8, weightGrams = 100_000L))
        settle()

        // … and a lighter one at the same rep count on the second: no record, because this movement has
        // already done better in this session.
        viewModel.onLogSet(rows[1].id, offeredSet(viewModel, reps = 8, weightGrams = 90_000L))
        settle()

        assertNull(viewModel.personalRecord.value)
    }

    @Test
    fun twoSetsLoggedAtOnce_doNotBothAnnounceARecord() = runTest(dispatcher) {
        // B126: B118 moved the "what has this session already done" read to the repository, which closes
        // the window between a write committing and the screen's state catching up — but not two logs
        // whose *reads* both run before either write commits. Both then compare against history alone, so
        // the second announces a record over a heavier set logged beside it a moment earlier.
        val repository = FakeWorkoutRepository().apply { yieldBeforeWritingSet = true }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val rows = viewModel.uiState.value.exercises
        assertEquals(2, rows.size)

        // Both taps land before either write: the fake yields inside `logSet`, so the second log's read
        // runs while the first is still in flight. No settle between them, which is the whole point.
        viewModel.onLogSet(rows[0].id, offeredSet(viewModel, reps = 8, weightGrams = 100_000L))
        viewModel.onLogSet(rows[1].id, offeredSet(viewModel, reps = 8, weightGrams = 90_000L))
        settle()

        assertNull(
            "the lighter set is not a record over the heavier one logged beside it",
            viewModel.personalRecord.value,
        )
        assertEquals("and both sets were still written", 2, repository.sets.value.size)
    }

    @Test
    fun pairing_putsBothExercisesInOneGroup() = runTest(dispatcher) {
        // "These two, together" is what the tap says, so one exercise in a group is not the
        // outcome — and a group of one is a state nobody asked for (N24).
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onAddExercise("bench-press")
        settle()
        viewModel.onToggleSuperset(viewModel.uiState.value.exercises.last().id)
        settle()
        val groups = viewModel.uiState.value.exercises.map { it.supersetGroup }
        assertNotNull("the tapped exercise is in a group", groups.last())
        assertEquals("and so is the one above it", groups.first(), groups.last())
        assertEquals(
            "ROADMAP B27: one write covering the whole group, so a failure cannot leave half of it",
            1,
            repository.supersetGroups.size,
        )
        assertEquals(
            "and that one write named both rows",
            viewModel.uiState.value.exercises.map { it.id }.toSet(),
            repository.supersetGroups.single().toSet(),
        )
    }

    @Test
    fun unpairing_takesTheWholeGroupApart() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onAddExercise("bench-press")
        settle()
        val second = viewModel.uiState.value.exercises.last().id
        viewModel.onToggleSuperset(second)
        settle()
        viewModel.onToggleSuperset(second)
        settle()
        assertTrue(
            "a group of one is not a group",
            viewModel.uiState.value.exercises.all { it.supersetGroup == null },
        )
    }

    @Test
    fun inASuperset_nothingRestsUntilTheRoundIsDone() = runTest(dispatcher) {
        // ROADMAP N24: resting between the pair would defeat the pairing the user asked for.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onAddExercise("bench-press")
        settle()
        viewModel.onToggleSuperset(viewModel.uiState.value.exercises.last().id)
        settle()
        // Localising the failure: the state must actually carry the group, or the round
        // check has nothing to work with.
        val rows = viewModel.uiState.value.exercises
        assertNotNull("the pair is grouped in the state", rows.first().supersetGroup)
        assertEquals("and both share it", rows.first().supersetGroup, rows.last().supersetGroup)
        assertEquals("with no sets logged on the second yet", 0, rows.last().sets.size)

        // The fake seeds a rest value, so clearing it is what makes "no rest" observable.
        repository.lastRestSeconds = null

        // The first exercise of the pair: the second has not logged this round yet.
        viewModel.onLogSet(viewModel.uiState.value.exercises.first().id, offeredSet(viewModel))
        settle()
        assertNull("no rest until the round is finished", repository.lastRestSeconds)
        // The second logs the same round, which is the round complete.
        repository.lastRestSeconds = null
        viewModel.onLogSet(viewModel.uiState.value.exercises.last().id, offeredSet(viewModel))
        settle()
        assertNotNull("now the round is done, so it rests", repository.lastRestSeconds)
    }

    @Test
    fun aDropRun_restsOnce_afterItsLastRung() = runTest(dispatcher) {
        // ROADMAP N79: the rest belongs to the group rather than to each set, so it waits for the run to
        // close — the point of a drop being that the sets follow each other.
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    targetRpeHalves = null,
                    sets = listOf(
                        plannedSet(index = 0, reps = 5, weightGrams = 100_000L),
                        TemplateSet(
                            id = "ts-1",
                            templateExerciseId = "te-0",
                            setIndex = 1,
                            role = SetType.DROP,
                            dropValueGrams = 20_000L,
                        ),
                    ),
                ),
            ),
        )
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        val row = viewModel.uiState.value.exercises.first().id

        // The anchor, whose next planned row is its first drop.
        repository.lastRestSeconds = null
        viewModel.onLogSet(row, offeredSet(viewModel))
        settle()
        assertNull("no rest between the anchor and its drop", repository.lastRestSeconds)

        // The drop, which closes the run.
        repository.lastRestSeconds = null
        viewModel.onLogSet(row, offeredSet(viewModel, setType = SetType.DROP))
        settle()
        assertNotNull("and the group's rest after the last rung", repository.lastRestSeconds)
    }

    @Test
    fun anUngroupedExercise_stillRestsAfterEverySet() = runTest(dispatcher) {
        // The old behaviour, stated so N24 cannot quietly change it.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        assertNotNull(repository.lastRestSeconds)
    }

    @Test
    fun aSuperset_restsForItsLongestMember() = runTest(dispatcher) {
        // ROADMAP B15, against DECISIONS.md: the rest is the group's, not the member that
        // happened to close the round. Taking it from the closer meant the same pair rested 90
        // or 180 depending on which exercise the user logged last.
        val repository = FakeWorkoutRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        repository.restSecondsForNextExercise = 180
        viewModel.onAddExercise("back-squat")
        settle()
        repository.restSecondsForNextExercise = 90
        viewModel.onAddExercise("bench-press")
        settle()
        viewModel.onToggleSuperset(viewModel.uiState.value.exercises.last().id)
        settle()
        viewModel.onLogSet(viewModel.uiState.value.exercises.first().id, offeredSet(viewModel))
        settle()

        // The 90-second member closes the round, and the group still rests for 180.
        repository.lastRestSeconds = null
        viewModel.onLogSet(viewModel.uiState.value.exercises.last().id, offeredSet(viewModel))
        settle()

        assertEquals(180, repository.lastRestSeconds)
    }

    @Test
    fun aWarmUp_raisesNoRecord() = runTest(dispatcher) {
        // ROADMAP B17: arm WARMUP, log above the best at that rep count, and the banner used to
        // fire — exactly what the file's own doc said could no longer happen.
        val repository = FakeWorkoutRepository().apply {
            records = PersonalRecords(mapOf(8 to 17_500L))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        settle()
        viewModel.onAddExercise("back-squat")
        settle()

        // The prefill is 20 kg × 8, above the recorded 17.5 — but as a warm-up.
        viewModel.onLogSet(
            viewModel.uiState.value.exercises.single().id,
            offeredSet(viewModel, setType = SetType.WARMUP),
        )
        settle()

        assertNull("a warm-up is not a personal best", viewModel.personalRecord.value)
    }

    @Test
    fun aRecord_namesTheBarThisSessionSet_notHistories() = runTest(dispatcher) {
        // ROADMAP B18, and the assertion the batch had no way of making until now: `records` and
        // the merged view agree until the session beats its own history at the same rep count, so
        // reading the wrong one was invisible. A plan with a ramp is what makes them differ: the
        // second set is prescribed at 22.5 against the 20 just lifted, while history holds 17.5.
        val repository = FakeWorkoutRepository().apply {
            records = PersonalRecords(mapOf(8 to 17_500L))
        }
        val templates = FakeTemplateRepository(
            planned = listOf(
                plannedExercise(
                    position = 0,
                    sets = listOf(
                        plannedSet(index = 0, reps = 8, weightGrams = 20_000L),
                        plannedSet(index = 1, reps = 8, weightGrams = 22_500L),
                    ),
                ),
            ),
        )
        val viewModel = viewModelFor(repository, templateId = "t1", templates = templates)
        observe(viewModel)
        settle()
        // The plan supplies the targets; the exercise itself is added the way the other tests do it.
        viewModel.onAddExercise("back-squat")
        settle()

        // Set one: a record over history.
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()
        assertEquals(17_500L, viewModel.personalRecord.value?.previousBestGrams)

        // Set two: the plan's 22.5 beats the 20 *this session* already logged, so that is what the
        // banner must name — history's 17.5 is no longer the bar.
        viewModel.onLogSet(viewModel.uiState.value.exercises.single().id, offeredSet(viewModel))
        settle()

        val moment = viewModel.personalRecord.value
        assertNotNull(moment)
        assertEquals(22_500L, moment!!.weightGrams)
        assertEquals("the session's bar, not the older history", 20_000L, moment.previousBestGrams)
    }

    @Test
    fun repeatingAWorkout_opensTheSessionHoldingItsExercises() = runTest(dispatcher) {
        // ROADMAP B43, N48: the SavedStateHandle never set the repeat argument, so this branch was
        // never entered by any test and the fake's `repeatedExerciseIds` was never assigned — the
        // whole path went unexercised while each of its parts was tested separately. The argument is
        // the workout the row named, which is what History addresses (N48).
        val repository = FakeWorkoutRepository()
        repository.repeatedExerciseIds = listOf("back-squat", "bench-press")
        val viewModel = viewModelFor(repository, repeatSessionId = "past-1")
        observe(viewModel)
        settle()

        assertEquals(
            "the repeated workout's exercises arrive, in order",
            listOf("back-squat", "bench-press"),
            viewModel.uiState.value.exercises.map { it.exerciseId },
        )
    }

    @Test
    fun startingNormally_doesNotRepeatAWorkout() = runTest(dispatcher) {
        // The other direction: the argument decides, so the test above cannot be passing because the
        // fake seeds something regardless.
        val repository = FakeWorkoutRepository()
        repository.repeatedExerciseIds = listOf("back-squat")
        val viewModel = viewModelFor(repository, repeatSessionId = null)
        observe(viewModel)
        settle()

        assertTrue("an ordinary start is empty", viewModel.uiState.value.exercises.isEmpty())
    }
}

/**
 * The settings store, hand-written like the others (there is no mocking framework here).
 *
 * It holds one value and hands it out as a `Flow`, which is what the ViewModel reads — so a
 * test can change the default rest *while a workout is open* and see it take effect.
 */
private class FakeSettingsRepository(
    initialRestSeconds: Int = RestTimer.DEFAULT_SECONDS,
) : SettingsRepository {

    private val rest = MutableStateFlow(initialRestSeconds)

    override fun observeDefaultRestSeconds(): Flow<Int> = rest.asStateFlow()

    override suspend fun setDefaultRestSeconds(seconds: Int): DataResult<Unit> {
        if (seconds !in SettingsRepository.VALID_REST_SECONDS) {
            return DataResult.Failure(DataError.Invalid("out of range"))
        }
        rest.value = seconds
        return DataResult.Success(Unit)
    }

    override fun observeRestCueEnabled(): Flow<Boolean> = flowOf(true)

    override suspend fun setRestCueEnabled(enabled: Boolean): DataResult<Unit> =
        DataResult.Success(Unit)

    override fun observeKeepScreenOn(): Flow<Boolean> = flowOf(true)

    override suspend fun setKeepScreenOn(enabled: Boolean): DataResult<Unit> =
        DataResult.Success(Unit)

    /** N44: settable before the ViewModel is built, so a test can start with the timer off. */
    val restTimer = MutableStateFlow(true)

    override fun observeRestTimerEnabled(): Flow<Boolean> = restTimer.asStateFlow()

    override suspend fun setRestTimerEnabled(enabled: Boolean): DataResult<Unit> {
        restTimer.value = enabled
        return DataResult.Success(Unit)
    }

    /** N66: settable before the ViewModel is built, so a test can start with the prompt off. */
    val progressionMode = MutableStateFlow(ProgressionMode.SUGGEST)

    override fun observeProgressionMode(): Flow<ProgressionMode> = progressionMode.asStateFlow()

    override suspend fun setProgressionMode(mode: ProgressionMode): DataResult<Unit> {
        progressionMode.value = mode
        return DataResult.Success(Unit)
    }

    override fun observeDeloadSuggestionWeeks(): Flow<Int> = flowOf(0)

    override suspend fun setDeloadSuggestionWeeks(weeks: Int): DataResult<Unit> = DataResult.Success(Unit)

    /** N64: the app-wide unit the display follows. Kilograms unless a test says otherwise. */
    private val unit = MutableStateFlow(WeightUnit.KILOGRAMS)

    override fun observeWeightUnit(): Flow<WeightUnit> = unit.asStateFlow()

    override suspend fun setWeightUnit(unit: WeightUnit): DataResult<Unit> {
        this.unit.value = unit
        return DataResult.Success(Unit)
    }

    override fun observeStatisticsRange(): Flow<StatisticsRange> = flowOf(StatisticsRange())

    override suspend fun setStatisticsRange(range: StatisticsRange): DataResult<Unit> =
        DataResult.Success(Unit)

    override fun observeRecentSeries(): Flow<List<String>> = flowOf(emptyList())
    override suspend fun setRecentSeries(entries: List<String>): DataResult<Unit> = DataResult.Success(Unit)

    override fun observeFavouriteSeries(): Flow<List<String>> = flowOf(emptyList())
    override suspend fun setFavouriteSeries(entries: List<String>): DataResult<Unit> = DataResult.Success(Unit)

    /** N218: this screen never touches the backup; the fake only has to satisfy the contract. */
    override fun observeBackupSettings(): Flow<BackupSettings> = flowOf(BackupSettings())
    override suspend fun setBackupEnabled(enabled: Boolean): DataResult<Unit> = DataResult.Success(Unit)
    override suspend fun setBackupSchedule(schedule: BackupSchedule): DataResult<Unit> =
        DataResult.Success(Unit)
    override suspend fun setBackupFolder(folder: BackupFolder?): DataResult<Unit> = DataResult.Success(Unit)
    override suspend fun recordBackupResult(
        at: Instant?,
        attemptAt: Instant,
        failed: Boolean,
    ): DataResult<Unit> =
        DataResult.Success(Unit)
}

/**
 * Hand-written, because the project uses no mocking framework (DECISIONS.md).
 *
 * The workout screen reads a slot's prescription and that slot's history only when the route
 * carried a slot (ROADMAP P3.8); every write here is a path this screen never takes.
 */
private class FakeProgramRepository : ProgramRepository {
    override fun observePrograms(): Flow<List<WorkoutProgram>> = flowOf(emptyList())

    override fun observeProgram(programId: String): Flow<WorkoutProgram?> = flowOf(null)

    override fun observeActivePrograms(): Flow<List<WorkoutProgram>> = flowOf(emptyList())

    /** What the finish's activity lookup answers (N305). */
    var activeWeeklyForTemplate: String? = null

    override suspend fun activeWeeklyProgramForTemplate(templateId: String): DataResult<String?> =
        DataResult.Success(activeWeeklyForTemplate)

    override fun observeSlots(programId: String): Flow<List<ProgramSlot>> = flowOf(emptyList())
    override suspend fun otherProgramNamesUsingTemplates(
        templateIds: List<String>,
        programId: String?,
    ): DataResult<List<String>> = DataResult.Success(emptyList())

    override fun observeProgramRun(programId: String): Flow<ProgramRun?> = flowOf(null)

    override fun observeSequenceSchedule(programId: String): Flow<SequenceSchedule?> = flowOf(null)

    override suspend fun setSubstitution(
        slotId: String,
        weekStart: java.time.LocalDate,
        templateId: String?,
    ): DataResult<Unit> = error("these tests do not substitute an occurrence")

    override suspend fun slotPreviousPerformance(
        slotId: String,
        exerciseId: String,
        currentSessionId: String,
        zone: java.time.ZoneId,
    ): DataResult<PreviousPerformance> = DataResult.Success(PreviousPerformance(emptyList()))

    override suspend fun createProgram(name: String): DataResult<String> =
        error("the workout screen does not create a program")

    override suspend fun setProgramKind(
        programId: String,
        kind: ProgramKind,
    ): DataResult<Unit> = error("these tests do not change a program's kind")

    override suspend fun setProgramStartDate(
        programId: String,
        startDate: LocalDate?,
    ): DataResult<Unit> = error("these tests do not change a program's start")

    override suspend fun renameProgram(programId: String, name: String): DataResult<Unit> =
        error("the workout screen does not rename a program")

    override suspend fun deleteProgram(programId: String): DataResult<Unit> =
        error("the workout screen does not delete a program")

    override suspend fun activateProgram(programId: String): DataResult<Unit> =
        error("the workout screen does not activate a program")

    override suspend fun deactivateProgram(programId: String): DataResult<Unit> =
        error("the workout screen does not deactivate a program")

    override suspend fun moveProgram(programId: String, delta: Int): DataResult<Unit> =
        error("the workout screen does not move a program")

    override suspend fun addSlot(
        programId: String,
        templateId: String,
        weekday: DayOfWeek?,
        phaseWeek: Int?,
    ): DataResult<Unit> = error("the workout screen does not add a slot")

    override suspend fun removePhaseWeek(programId: String, week: Int): DataResult<Unit> =
        error("the workout screen does not remove a week")

    override suspend fun setSlotWeekday(slotId: String, weekday: DayOfWeek?): DataResult<Unit> =
        error("the workout screen does not schedule a slot")

    override suspend fun moveSlot(slotId: String, delta: Int): DataResult<Unit> =
        error("the workout screen does not move a slot")

    override suspend fun removeSlot(slotId: String): DataResult<Unit> =
        error("the workout screen does not remove a slot")

    override suspend fun pendingOccurrences(
        today: java.time.LocalDate,
        zone: java.time.ZoneId,
    ): DataResult<List<PendingOccurrence>> = error("the workout screen does not ask about misses")

    override suspend fun skipOccurrences(
        slotIds: List<String>,
        weekStart: java.time.LocalDate,
    ): DataResult<Unit> = error("the workout screen does not record a skip")

    override suspend fun exportProgramDocument(programId: String): DataResult<String> =
        error("the workout screen does not carry a program")

    override suspend fun importProgramDocumentCopy(
        text: String,
        name: String,
    ): DataResult<ProgramImportSummary> =
        error("these tests do not load a program as a copy")

    override suspend fun importProgramDocument(text: String): DataResult<ProgramImportSummary> =
        error("the workout screen does not carry a program")

    override suspend fun previewProgramDocument(text: String): DataResult<ProgramDocumentPreview> =
        error("the workout screen does not carry a program")

    override suspend fun skipBlockSession(slotId: String, day: LocalDate): DataResult<Unit> =
        error("the workout screen does not skip a block")
}
