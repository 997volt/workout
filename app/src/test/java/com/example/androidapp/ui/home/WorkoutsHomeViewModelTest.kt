package com.example.androidapp.ui.home

import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.TimeSource
import com.example.androidapp.domain.ZoneSource
import com.example.androidapp.domain.model.AdherenceReport
import com.example.androidapp.domain.model.BlockProgress
import com.example.androidapp.domain.model.DayOccurrence
import com.example.androidapp.domain.model.MonthlyRatio
import com.example.androidapp.domain.model.OccurrenceState
import com.example.androidapp.domain.model.PendingOccurrence
import com.example.androidapp.domain.model.ProgramKind
import com.example.androidapp.domain.model.ProgramSlot
import com.example.androidapp.domain.model.SequenceSchedule
import com.example.androidapp.domain.model.Streak
import com.example.androidapp.domain.model.WorkoutProgram
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.domain.repository.AdherenceRepository
import com.example.androidapp.ui.testing.FakeDeloadRepository
import com.example.androidapp.ui.testing.FakeMeasurementRepository
import com.example.androidapp.ui.testing.FakeProgramRepository
import com.example.androidapp.ui.testing.FakeTemplateRepository
import com.example.androidapp.ui.testing.FakeWorkoutRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * Home's destructive handlers (ROADMAP N89, N195, P3.11).
 *
 * The plan rule and the screens have their own tests; what had none is what these three writes are keyed
 * to. Two of them — a skipped block session and a substitution — are dated by the **screen's** captured
 * day rather than a live clock reading (N286), and getting that wrong writes a skip or a stand-in for the
 * wrong occurrence, which is not a visible error until the next session is due.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutsHomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val workouts = FakeWorkoutRepository()
    private val programs = FakeProgramRepository()

    /** A Wednesday, so its week starts on the Monday this test asserts against. */
    private var now: Instant = Instant.parse("2026-10-07T12:00:00Z")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        deloads: FakeDeloadRepository = FakeDeloadRepository(),
        adherence: FakeAdherenceRepository = FakeAdherenceRepository(),
    ) = WorkoutsHomeViewModel(
        workoutRepository = workouts,
        templateRepository = FakeTemplateRepository(),
        programRepository = programs,
        deloadRepository = deloads,
        measurementRepository = FakeMeasurementRepository(),
        adherenceRepository = adherence,
        timeSource = TimeSource { now },
        zoneSource = ZoneSource { ZoneId.of("UTC") },
    )

    @Test
    fun discardingTheOpenWorkout_deletesThatSession_andReturnsTheWritesOutcome() = runTest(dispatcher) {
        workouts.activeSession.value = WorkoutSession(
            id = "open-1",
            startedAt = Instant.parse("2026-10-07T07:00:00Z"),
        )
        val viewModel = viewModel()

        // A refusal is a value, not a silent no-op: the notice Home shows reads exactly this (F7).
        val refused = DataResult.Failure(DataError.Storage(IOException("locked")))
        workouts.deleteResult = refused
        assertThat(viewModel.discardActiveWorkout()).isEqualTo(refused)

        workouts.deleteResult = DataResult.Success(Unit)
        assertThat(viewModel.discardActiveWorkout()).isEqualTo(DataResult.Success(Unit))
        assertThat(workouts.deletedSessions).containsExactly("open-1", "open-1").inOrder()
    }

    @Test
    fun skippingABlockSession_isDatedTheScreensOwnDay_untilAResumeReReadsIt() = runTest(dispatcher) {
        val viewModel = viewModel()

        // The clock moves across the weekend, but this screen was opened on the Wednesday: the occurrence
        // the lifter is looking at is that day's (N286).
        now = Instant.parse("2026-10-12T06:00:00Z")
        assertThat(viewModel.skipBlockSession("slot-1")).isEqualTo(DataResult.Success(Unit))
        assertThat(programs.blockSkips).containsExactly("slot-1" to LocalDate.of(2026, 10, 7))

        viewModel.onResume()
        assertThat(viewModel.skipBlockSession("slot-2")).isEqualTo(DataResult.Success(Unit))
        assertThat(programs.blockSkips.last()).isEqualTo("slot-2" to LocalDate.of(2026, 10, 12))
    }

    @Test
    fun aSubstitution_isKeyedToTheCapturedWeek_andNullRestoresTheSlotsOwnWorkout() = runTest(dispatcher) {
        val viewModel = viewModel()

        // Wednesday of the week of 5 October. The clock is moved into the next week without a resume, so a
        // live read here would record the stand-in against a week nobody is looking at (P3.11).
        now = Instant.parse("2026-10-14T06:00:00Z")
        assertThat(viewModel.setSubstitution("slot-1", "template-alt")).isEqualTo(DataResult.Success(Unit))
        assertThat(programs.substitutions)
            .containsExactly(Triple("slot-1", LocalDate.of(2026, 10, 5), "template-alt"))

        assertThat(viewModel.setSubstitution("slot-1", null)).isEqualTo(DataResult.Success(Unit))
        assertThat(programs.substitutions.last())
            .isEqualTo(Triple("slot-1", LocalDate.of(2026, 10, 5), null))
    }

    @Test
    fun theExemptBanner_isRaisedOnlyWhenEveryWeeklyProgramIsExempt() = runTest(dispatcher) {
        // B406: the banner speaks for the whole screen, so one exempt program beside a scored one must not
        // say "this week is not scored" — and a block never raises it, because a block has no scored week.
        val week = LocalDate.of(2026, 10, 5)
        programs.activePrograms.value = listOf(
            weekly(id = "a"),
            weekly(id = "b"),
            WorkoutProgram(id = "block", name = "Base", isActive = true, kind = ProgramKind.SEQUENCE),
        )
        val deloads = FakeDeloadRepository()
        deloads.marksByWeek.value = mapOf(week to setOf("a", "block"))
        val viewModel = viewModel(deloads)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isExemptWeek).isFalse()

        deloads.marksByWeek.value = mapOf(week to setOf("a", "b"))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isExemptWeek).isTrue()
    }

    @Test
    fun aMissedDay_reachesTheState() = runTest(dispatcher) {
        // N399: home draws its catch-up card from the same pending query the start gate asks, so the two
        // cannot disagree about which day is outstanding.
        programs.pending = listOf(missedDay())
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.catchUp?.plan?.slotId).isEqualTo("slot-missed")
        assertThat(viewModel.uiState.value.catchUp?.remaining).isEqualTo(0)
    }

    @Test
    fun withNothingMissed_theStateOffersNoCard() = runTest(dispatcher) {
        // An ordinary day, and the one that must not grow a row.
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.catchUp).isNull()
    }

    @Test
    fun skippingTheMissedDay_writesItsOwnWeek() = runTest(dispatcher) {
        // N399: the write is the gate's Continue for one day, keyed to the week the card was drawn in, so a
        // card pressed just after midnight still settles the week it named.
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val result = viewModel.skipOccurrence("slot-missed")

        assertThat(result).isInstanceOf(DataResult.Success::class.java)
        assertThat(programs.skips).containsExactly(listOf("slot-missed") to LocalDate.of(2026, 10, 5))
    }

    @Test
    fun aLandedSkip_takesTheCardAway_atOnce() = runTest(dispatcher) {
        // N399: the card must go when the answer is given. The schedule is one suspended read rather than a
        // live query, so a skip that did not re-ask left its own card on the screen until the day rolled over
        // — which is the one thing *Skip* exists to prevent.
        programs.pending = listOf(missedDay())
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.catchUp?.plan?.slotId).isEqualTo("slot-missed")

        viewModel.skipOccurrence("slot-missed")
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.catchUp).isNull()
    }

    @Test
    fun aResume_reReadsWhatIsStillOwed() = runTest(dispatcher) {
        // The other way the card goes stale: a session finished while home was away settles the day, and
        // the screen comes back to the same date it left. The day is unchanged, so the schedule is what the
        // resume has to re-ask for.
        programs.pending = listOf(missedDay())
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.catchUp).isNotNull()

        // The workout that settled it landed on another screen, so no write of this ViewModel's saw it.
        programs.pending = emptyList()
        viewModel.onResume()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.catchUp).isNull()
    }

    /** One missed occurrence, as the pending query answers it (ROADMAP N399). */
    private fun missedDay() = PendingOccurrence(
        slotId = "slot-missed",
        templateId = "t-missed",
        templateName = "Push",
        weekday = DayOfWeek.TUESDAY,
        date = LocalDate.of(2026, 10, 6),
        programName = "Upper/Lower",
        exerciseCount = 4,
    )

    @Test
    fun aBlocksMark_neverRaisesTheExemptBanner() = runTest(dispatcher) {
        val week = LocalDate.of(2026, 10, 5)
        programs.activePrograms.value = listOf(
            WorkoutProgram(id = "block", name = "Base", isActive = true, kind = ProgramKind.SEQUENCE),
        )
        val deloads = FakeDeloadRepository()
        deloads.marksByWeek.value = mapOf(week to setOf("block"))
        val viewModel = viewModel(deloads)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isExemptWeek).isFalse()
    }

    @Test
    fun aDayAFinishedSessionSettled_isNoLongerOffered() = runTest(dispatcher) {
        // N408: the report — finishing today's workout left its card on home. The occurrence is read the way
        // the calendar scores it (N408), and a done one leaves the day; the day says the training is done.
        val wednesday = LocalDate.of(2026, 10, 7)
        programs.activePrograms.value = listOf(weekly(id = "p1"))
        programs.slots.value = listOf(
            ProgramSlot(
                id = "slot-1",
                programId = "p1",
                templateId = "t1",
                position = 0,
                weekday = DayOfWeek.WEDNESDAY,
                templateName = "Push",
                exerciseCount = 3,
            ),
        )
        val adherence = FakeAdherenceRepository()
        adherence.day = DataResult.Success(
            listOf(
                DayOccurrence(
                    slotId = "slot-1",
                    templateId = "t1",
                    templateName = "Push",
                    date = wednesday,
                    weekStart = LocalDate.of(2026, 10, 5),
                    state = OccurrenceState.DONE,
                    canCorrect = false,
                ),
            ),
        )
        val viewModel = viewModel(adherence = adherence)
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.todaysPlan).isEmpty()
        assertThat(viewModel.uiState.value.todayDone).isTrue()
        assertThat(viewModel.uiState.value.planIsRestDay).isFalse()
    }

    @Test
    fun aBlockSessionTrainedToday_closesTheDay() = runTest(dispatcher) {
        // N408: a block's card advances when its session is matched, so the day it was due would fall back
        // to the rest line; the block's last session is what still says the training happened.
        val wednesday = LocalDate.of(2026, 10, 7)
        programs.activePrograms.value = listOf(
            WorkoutProgram(id = "block", name = "Base", kind = ProgramKind.SEQUENCE, isActive = true),
        )
        programs.sequenceSchedule.value = SequenceSchedule(
            next = null,
            due = null,
            isDue = false,
            length = 1,
            settled = 1,
            isComplete = true,
            lastSession = wednesday,
        )
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.todaysPlan).isEmpty()
        assertThat(viewModel.uiState.value.todayDone).isTrue()
        assertThat(viewModel.uiState.value.planIsRestDay).isFalse()
    }

    @Test
    fun anUndoneOccurrence_staysOnTheDaysList() = runTest(dispatcher) {
        // The ordinary day: something scheduled is still to do, and no occurrence is done.
        programs.activePrograms.value = listOf(weekly(id = "p1"))
        programs.slots.value = listOf(
            ProgramSlot(
                id = "slot-1",
                programId = "p1",
                templateId = "t1",
                position = 0,
                weekday = DayOfWeek.WEDNESDAY,
                templateName = "Push",
                exerciseCount = 3,
            ),
        )
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.todaysPlan.map { it.id }).containsExactly("slot-1")
        assertThat(viewModel.uiState.value.todayDone).isFalse()
    }

    /** The adherence port home reads for today's settled occurrences (N408); nothing else is read here. */
    private class FakeAdherenceRepository : AdherenceRepository {
        var day: DataResult<List<DayOccurrence>> = DataResult.Success(emptyList())

        override suspend fun occurrencesOn(
            date: LocalDate,
            today: LocalDate,
            zone: ZoneId,
        ): DataResult<List<DayOccurrence>> = day

        override fun observeBlockProgress(): Flow<List<BlockProgress>> = flowOf(emptyList())

        override suspend fun monthAdherence(
            month: YearMonth,
            today: LocalDate,
            zone: ZoneId,
        ): DataResult<AdherenceReport> = error("not read")

        override suspend fun setDeloadWeek(
            programId: String,
            weekStart: LocalDate,
            marked: Boolean,
        ): DataResult<Unit> = error("not written")

        override suspend fun streak(today: LocalDate, zone: ZoneId): DataResult<Streak?> = error("not read")

        override suspend fun ratioHistory(
            months: Int,
            today: LocalDate,
            zone: ZoneId,
        ): DataResult<List<MonthlyRatio>> = error("not read")

        override suspend fun setOccurrenceSkipped(
            slotId: String,
            weekStart: LocalDate,
            skipped: Boolean,
        ): DataResult<Unit> = error("not written")
    }

    private fun weekly(id: String) = WorkoutProgram(id = id, name = id.uppercase(), isActive = true)
}
