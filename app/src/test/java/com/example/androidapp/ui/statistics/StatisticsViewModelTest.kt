package com.example.androidapp.ui.statistics

import androidx.lifecycle.SavedStateHandle
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.TimeSource
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.BackupFolder
import com.example.androidapp.domain.model.BackupSchedule
import com.example.androidapp.domain.model.BackupSettings
import com.example.androidapp.domain.model.BodyMeasurement
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Exercise
import com.example.androidapp.domain.model.ExerciseTrendMetric
import com.example.androidapp.domain.model.ExerciseTrendPoint
import com.example.androidapp.domain.model.ExerciseWorkingSets
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.LatestWeight
import com.example.androidapp.domain.model.MeasurementKind
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.PlanTarget
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.RangeKind
import com.example.androidapp.domain.model.RecordEvent
import com.example.androidapp.domain.model.RowKind
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.StatisticsRange
import com.example.androidapp.domain.model.TapeSite
import com.example.androidapp.domain.model.TemplateSession
import com.example.androidapp.domain.model.TrendMetric
import com.example.androidapp.domain.model.TrendPoint
import com.example.androidapp.domain.model.WeightGoal
import com.example.androidapp.domain.model.WeightGoalKind
import com.example.androidapp.domain.model.WorkoutSummary
import com.example.androidapp.domain.model.jointSiteKey
import com.example.androidapp.domain.model.kind
import com.example.androidapp.domain.model.statedWeightGrams
import com.example.androidapp.domain.repository.ExerciseRepository
import com.example.androidapp.domain.repository.GoalPeriod
import com.example.androidapp.domain.repository.GoalRepository
import com.example.androidapp.domain.repository.MeasurementRepository
import com.example.androidapp.domain.repository.MergeSummary
import com.example.androidapp.domain.repository.SettingsRepository
import com.example.androidapp.domain.repository.StatisticsRepository
import com.example.androidapp.domain.repository.TrendsRepository
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * What the Statistics screen reads (ROADMAP N35).
 *
 * The interesting assertions are the wiring: which source each metric comes from, that the range reaches
 * both the totals and the series, and that a metric needing a lift says so rather than drawing nothing.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val now = Instant.parse("2026-10-02T09:00:00Z")
    private val zone: ZoneId = ZoneId.systemDefault()
    private val today: LocalDate = now.atZone(zone).toLocalDate()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun daysAgo(days: Long): Instant = today.minusDays(days).atTime(12, 0).atZone(zone).toInstant()

    @Test
    fun theRangeComesFromTheStore_andBodyweightIsTheDefaultMetric() = runTest(dispatcher) {
        val viewModel = viewModel(range = StatisticsRange(RangeKind.LAST_MONTH))
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.range.kind).isEqualTo(RangeKind.LAST_MONTH)
        assertThat(viewModel.uiState.value.selection.metric).isEqualTo(MetricKey.Body(BodyMetric.WEIGHT))
    }

    @Test
    fun theOverview_countsTheWorkoutsInTheRange() = runTest(dispatcher) {
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.LAST_7_DAYS),
            sessions = listOf(
                summary(daysAgo(1), volume = 10_000L),
                summary(daysAgo(3), volume = 5_000L),
                // Two months old: outside the window, so it must not be counted.
                summary(daysAgo(60), volume = 999_000L),
            ),
            records = 3,
        )
        observe(viewModel)
        advanceUntilIdle()

        val overview = viewModel.uiState.value.overview
        assertThat(overview.workouts).isEqualTo(2)
        assertThat(overview.volumeGrams).isEqualTo(15_000L)
        assertWithMessage("the record count comes from its own query").that(overview.personalRecords).isEqualTo(3)
    }

    @Test
    fun theSeries_isTheSelectedMetric_filteredToTheRange() = runTest(dispatcher) {
        // Two weigh-ins inside the window and one long before it.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.LAST_7_DAYS),
            body = listOf(
                measurement(daysAgo(1), weight = 82_000L),
                measurement(daysAgo(4), weight = 83_000L),
                measurement(daysAgo(90), weight = 90_000L),
            ),
        )
        observe(viewModel)
        advanceUntilIdle()

        val series = viewModel.uiState.value.series
        assertWithMessage("only the readings inside the window").that(series?.readings?.size).isEqualTo(2)
        assertThat(series?.readings?.first()?.value).isEqualTo(83_000.0)
    }

    @Test
    fun theGoalHistory_isReadFromTheWholeSeries_notTheChartWindow() = runTest(dispatcher) {
        // B141: a period's verdict is about the readings **in that period**, so it must not move with the
        // range chips — and on the default seven-day range a rate could never clear N98's floor at all.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.LAST_7_DAYS),
            body = listOf(
                measurement(daysAgo(1), weight = 82_000L),
                measurement(daysAgo(90), weight = 75_000L),
            ),
        )
        observe(viewModel)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertWithMessage("the chart keeps only the window").that(state.series?.readings?.size).isEqualTo(1)
        assertWithMessage("the history keeps every reading").that(state.goalReadings.size).isEqualTo(2)
    }

    @Test
    fun aWorkoutMetric_readsTheWorkoutsOwnPoints() = runTest(dispatcher) {
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            points = listOf(TrendPoint(startedAt = daysAgo(1), averageRpe = 8.0)),
        )
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSelectMetric(MetricKey.Workout(TrendMetric.RPE))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.series?.readings?.single()?.value).isEqualTo(8.0)
    }

    @Test
    fun aPerSiteJointMetric_readsTheChosenLiftsPoints() = runTest(dispatcher) {
        // ROADMAP N130's per-lift half, and the wiring a type test got wrong: the ViewModel used to load
        // the per-exercise read only for `MetricKey.Exercise`, so a per-site joint series would have drawn
        // an empty chart over data the repository already had. The registry answers instead.
        val trends = FakeTrendsRepository(
            exercisePoints = listOf(
                ExerciseTrendPoint(
                    startedAt = daysAgo(2),
                    jointPainBySite = mapOf(jointSiteKey(Joint.KNEE, Side.LEFT) to 7.0),
                ),
            ),
        )
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), trends = trends)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSelectMetric(MetricKey.ExerciseJointSite(Joint.KNEE, Side.LEFT))
        advanceUntilIdle()
        assertWithMessage("a joint site is about a lift, so the screen asks for one")
            .that(viewModel.uiState.value.needsExercise)
            .isTrue()
        assertWithMessage("and it does not read the per-lift series until one is chosen")
            .that(trends.askedFor)
            .isNull()

        viewModel.onSelectExercise("back-squat")
        advanceUntilIdle()

        assertThat(trends.askedFor).containsExactly("back-squat")
        assertThat(viewModel.uiState.value.series?.readings?.single()?.value).isEqualTo(7.0)
    }

    @Test
    fun anExerciseMetric_readsTheChosenLiftsPoints() = runTest(dispatcher) {
        val trends = FakeTrendsRepository(
            exercisePoints = listOf(
                ExerciseTrendPoint(startedAt = daysAgo(2), volumeGrams = 4_000_000L),
            ),
        )
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), trends = trends)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.VOLUME))
        advanceUntilIdle()
        assertWithMessage("with no lift chosen yet, the screen says so").that(viewModel.uiState.value.needsExercise)
            .isTrue()

        viewModel.onSelectExercise("back-squat")
        advanceUntilIdle()

        assertThat(trends.askedFor).containsExactly("back-squat")
        assertThat(viewModel.uiState.value.series?.readings?.single()?.value).isEqualTo(4_000_000.0)
        assertThat(viewModel.uiState.value.needsExercise).isEqualTo(false)
    }

    @Test
    fun choosingARange_storesIt() = runTest(dispatcher) {
        val settings = FakeSettingsRepository()
        val viewModel = viewModel(range = StatisticsRange(), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        val custom = StatisticsRange(RangeKind.CUSTOM, today.minusDays(30), today)
        viewModel.onSelectRange(custom)
        advanceUntilIdle()

        assertThat(settings.stored.value).isEqualTo(custom)
    }

    /** A measurement entry, with only the fields these tests care about. */
    private fun measurement(at: Instant, weight: Long) = BodyMeasurement(
        id = "m-$at",
        measuredAt = at,
        kind = MeasurementKind.DAILY,
        weightGrams = weight,
        tape = emptyMap<TapeSite, Long>(),
    )

    @Test
    fun arrivingWithALift_preselectsIt_andAStrengthMetric() {
        // What "how is my bench going" arrives with, from the library or from the lift just performed: an
        // Exercise series means nothing until a lift is chosen, so the screen must not land on bodyweight.
        val selection = initialSelection("bench-press")

        assertThat(selection.exerciseId).isEqualTo("bench-press")
        assertThat(selection.metric is MetricKey.Exercise).isTrue()
    }

    @Test
    fun arrivingWithNoLift_startsOnBodyweight() {
        assertThat(initialSelection(null)).isEqualTo(StatisticsSelection())
    }

    @Test
    fun theLibrary_reachesTheState_forTheLiftPicker() = runTest(dispatcher) {
        // The picker offers the library's names and nothing else: a second way to name a lift would be a
        // second thing to keep in step with it.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(lift("back-squat", "Back Squat"), lift("bench-press", "Barbell Bench Press")),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.lifts.map { it.name }).isEqualTo(listOf("Back Squat", "Barbell Bench Press"))
    }

    @Test
    fun theLiftPicker_offersAHead_onlyWhereTheMetricReadsOne() = runTest(dispatcher) {
        // ROADMAP N97, B98: this is the one list where a head *is* offered — N95's "never offered" is about
        // logging, and a head is still never named by a set. But it is offered only where the metric reads a
        // family: volume is a sum over one, while a heaviest set merged across a speed day and a competition
        // single would read as a decline that never happened — and a category is never named by a set, so
        // offering it there drew an empty chart under a label promising the family.
        val trends = FakeTrendsRepository()
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(
                lift("back-squat", "Back Squat"),
                lift("cat-bench", "Bench Press", rowKind = RowKind.CATEGORY),
                // A category a lifter has made and filed nothing under: it is not a family, so offering it
                // would promise one and draw nothing.
                lift("cat-empty", "Empty Family", rowKind = RowKind.CATEGORY),
                lift("barbell-bench-press", "Barbell Bench Press", parentId = "cat-bench"),
                // A brother, not a child (N110): the variation level is gone, so the paused lift is filed
                // under the same category as the barbell one — which is exactly the family the roll-up reads.
                lift("paused-bench", "Paused Bench", parentId = "cat-bench"),
            ),
            trends = trends,
        )
        observe(viewModel)
        advanceUntilIdle()

        assertWithMessage("the default metric reads one id, so no head is offered")
            .that(viewModel.uiState.value.lifts.map { it.name })
            .containsExactly("Back Squat", "Barbell Bench Press", "Paused Bench")

        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.VOLUME))
        advanceUntilIdle()
        assertWithMessage("volume offers the heads that head something")
            .that(viewModel.uiState.value.lifts.map { it.name })
            .containsExactly("Back Squat", "Bench Press", "Barbell Bench Press", "Paused Bench")

        viewModel.onSelectExercise("cat-bench")
        advanceUntilIdle()
        assertWithMessage("volume reads the whole family")
            .that(trends.askedFor)
            .containsExactly("cat-bench", "barbell-bench-press", "paused-bench")

        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.HEAVIEST_SET))
        advanceUntilIdle()
        assertWithMessage("a heaviest set offers movements only")
            .that(viewModel.uiState.value.lifts.map { it.name })
            .containsExactly("Back Squat", "Barbell Bench Press", "Paused Bench")
        assertWithMessage("and the head it can no longer offer is dropped rather than left hidden")
            .that(viewModel.uiState.value.selection.exerciseId)
            .isNull()
        assertWithMessage("so the picker pins nothing it no longer offers (N394)")
            .that(viewModel.uiState.value.liftIndex.current)
            .isNull()

        viewModel.onSelectExercise("barbell-bench-press")
        advanceUntilIdle()
        assertWithMessage("a heaviest set reads the row that was chosen")
            .that(trends.askedFor)
            .containsExactly("barbell-bench-press")
    }

    @Test
    fun theLiftIndex_pinsTheChosenLift_thenOrdersHistoryByRecency() = runTest(dispatcher) {
        // N394: a hundred-row menu against a chart put this morning's lift wherever its name fell. The
        // chosen lift is pinned first, the movements the history knows come newest first, and the untrained
        // rest is alphabetical — each lift exactly once.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(
                lift("back-squat", "Back Squat"),
                lift("bench-press", "Barbell Bench Press"),
                lift("deadlift", "Deadlift"),
                lift("overhead-press", "Overhead Press"),
            ),
            lastTrained = mapOf(
                "deadlift" to Instant.parse("2026-09-01T10:00:00Z"),
                "bench-press" to Instant.parse("2026-09-10T10:00:00Z"),
            ),
        )
        observe(viewModel)
        advanceUntilIdle()
        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.VOLUME))
        viewModel.onSelectExercise("overhead-press")
        advanceUntilIdle()

        val index = viewModel.uiState.value.liftIndex
        assertThat(index.current?.exercise?.name).isEqualTo("Overhead Press")
        assertWithMessage("the lifts with history come newest trained first")
            .that(index.trained.map { it.exercise.name })
            .containsExactly("Barbell Bench Press", "Deadlift").inOrder()
        assertWithMessage("and the lift in no session is in the alphabetical rest, not repeated")
            .that(index.rest.map { it.exercise.name })
            .containsExactly("Back Squat")
    }

    @Test
    fun aFailedRecencyRead_leavesTheLiftsAlphabetical_ratherThanEmpty() = runTest(dispatcher) {
        // The order is a convenience; a read that failed must not take the movements with it, and there is no
        // error state for an order that fell back — the picker still answers, alphabetically (N394).
        val lifts = listOf(lift("deadlift", "Deadlift"), lift("back-squat", "Back Squat"))
        val exercises = FakeExerciseRepository(lifts).apply {
            lastTrainedFailure = DataError.Storage(IllegalStateException("last trained"))
        }
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = lifts,
            exercises = exercises,
        )
        observe(viewModel)
        advanceUntilIdle()
        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.VOLUME))
        advanceUntilIdle()

        val index = viewModel.uiState.value.liftIndex
        assertThat(index.trained).isEmpty()
        assertThat(index.rest.map { it.exercise.name })
            .containsExactly("Back Squat", "Deadlift").inOrder()
        assertThat(viewModel.uiState.value.error).isNull()
    }

    @Test
    fun theLiftIndex_namesAFamily_whereTheMetricDoesNotOfferTheHead() = runTest(dispatcher) {
        // A search reaches the category, not just the name (N394): a movement filed under *Bench Press* is
        // found by "bench" even where its own name does not say it and the metric offers no head at all.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(
                lift("cat-bench", "Bench Press", rowKind = RowKind.CATEGORY),
                lift("close-grip-press", "Close Grip Press", parentId = "cat-bench"),
            ),
        )
        observe(viewModel)
        advanceUntilIdle()

        val index = viewModel.uiState.value.liftIndex
        assertWithMessage("the default metric reads one id, so the head is not offered")
            .that(index.all.map { it.exercise.name })
            .containsExactly("Close Grip Press")
        assertThat(index.all.single().family).isEqualTo("Bench Press")
        assertThat(index.matching("bench").map { it.exercise.name })
            .containsExactly("Close Grip Press")
    }

    @Test
    fun aFailedLiftRead_isAnErrorNotAnEmptyChart() = runTest(dispatcher) {
        // B460: the failed per-lift read was flattened to an empty series, so a trained lift drew nothing.
        val failure = DataError.Storage(IllegalStateException("trends"))
        val trends = FakeTrendsRepository().apply { exerciseFailure = failure }
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(lift("back-squat", "Back Squat")),
            trends = trends,
        )
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.VOLUME))
        viewModel.onSelectExercise("back-squat")
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.error).isEqualTo(failure)
    }

    @Test
    fun aFailedLibraryRead_isAnErrorWhenTheMetricNeedsALift() = runTest(dispatcher) {
        val failure = DataError.Storage(IllegalStateException("library"))
        val exercises = FakeExerciseRepository(emptyList()).apply { failureResult = failure }
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            exercises = exercises,
            lifts = listOf(lift("back-squat", "Back Squat")),
        )
        observe(viewModel)
        advanceUntilIdle()
        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.VOLUME))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.error).isEqualTo(failure)
    }

    @Test
    fun aFailedLibraryRead_doesNotHideABodyMetric() = runTest(dispatcher) {
        // B467: a body chart does not read the picker, so the library failure must not replace it.
        val exercises = FakeExerciseRepository(emptyList()).apply {
            failureResult = DataError.Storage(IllegalStateException("library"))
        }
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            body = listOf(measurement(daysAgo(1), weight = 82_000L)),
            exercises = exercises,
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.error).isNull()
        assertThat(viewModel.uiState.value.series).isNotNull()
    }

    @Test
    fun thePlanLines_areReadOverTheSameFamily_asTheSeries() = runTest(dispatcher) {
        // B143: a metric that accepts a head draws its whole family, so its plan lines have to be read over
        // that family — a set never names a category, and querying the chosen id alone drew the family's
        // readings with no plan line at all.
        val statistics = FakeStatisticsRepository(sessions = emptyList(), records = null)
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(
                lift("cat-bench", "Bench Press", rowKind = RowKind.CATEGORY),
                lift("barbell-bench-press", "Barbell Bench Press", parentId = "cat-bench"),
            ),
            statistics = statistics,
        )
        observe(viewModel)
        advanceUntilIdle()

        // RPE is the one level-shaped metric that also accepts a head, which is where the two halves meet.
        viewModel.onSelectMetric(MetricKey.Exercise(ExerciseTrendMetric.RPE))
        advanceUntilIdle()
        viewModel.onSelectExercise("cat-bench")
        advanceUntilIdle()

        assertThat(statistics.planIdsAsked)
            .containsExactly("cat-bench", "barbell-bench-press")
    }

    private fun lift(
        id: String,
        name: String,
        rowKind: RowKind = RowKind.MOVEMENT,
        parentId: String? = null,
    ) = Exercise(
        id = id,
        name = name,
        primaryMuscle = MuscleGroup.QUADS,
        secondaryMuscles = emptyList(),
        equipment = Equipment.BARBELL,
        movementPattern = MovementPattern.SQUAT,
        parentId = parentId,
        rowKind = rowKind,
    )

    private fun summary(at: Instant, volume: Long) = WorkoutSummary(
        id = "s-$at",
        startedAt = at,
        finishedAt = at.plusSeconds(3_600),
        exerciseCount = 1,
        setCount = 3,
        volumeGrams = volume,
        zoneOffsetMinutes = 0,
        repeatableExerciseCount = 1,
    )

    private fun viewModel(
        range: StatisticsRange,
        sessions: List<WorkoutSummary> = emptyList(),
        points: List<TrendPoint> = emptyList(),
        body: List<BodyMeasurement> = emptyList(),
        records: Int? = null,
        lifts: List<Exercise> = emptyList(),
        /** When each lift was last trained, for the picker's order (ROADMAP N394). */
        lastTrained: Map<String, Instant> = emptyMap(),
        goals: Map<String, Double> = emptyMap(),
        goalKinds: Map<String, String> = emptyMap(),
        // Defaults may reference earlier parameters, which is what keeps `points` from being a parameter
        // nobody reads — the bug this test found in its own fixture.
        trends: FakeTrendsRepository = FakeTrendsRepository(points = points),
        settings: FakeSettingsRepository = FakeSettingsRepository(range),
        // The two maps a test names are one **period** per metric, undated: what a goal written before
        // periods existed looks like on disk (N137).
        goalRepository: FakeGoalRepository = FakeGoalRepository(
            current = (goals.keys + goalKinds.keys).associateWith { metricId ->
                GoalPeriod(id = "p-$metricId", startedAt = null, kind = goalKinds[metricId], value = goals[metricId])
            },
        ),
        statistics: FakeStatisticsRepository = FakeStatisticsRepository(sessions, records),
        exercises: FakeExerciseRepository = FakeExerciseRepository(lifts, lastTrained),
    ) = StatisticsViewModel(
        settings = settings,
        goals = goalRepository,
        repositories = StatisticsRepositories(
            statistics = statistics,
            trends = trends,
            measurements = FakeMeasurementRepository(body),
            exercises = exercises,
        ),
        timeSource = TimeSource { now },
        savedStateHandle = SavedStateHandle(),
    )

    /**
     * A collect never returns, so it goes in the background scope: `runTest` cancels that at the end, and a
     * plain `launch` here would leave the test waiting a minute for a coroutine that is doing its job.
     */
    private fun TestScope.observe(viewModel: StatisticsViewModel) {
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
    }

    @Test
    fun aGoalForTheChosenMetric_reachesTheState() = runTest(dispatcher) {
        // The chart draws it and the row shows it, so this is where the screen's copy comes from.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.goal).isEqualTo(80_000.0)
    }

    @Test
    fun aStoredValueWithNoKind_readsAsATarget_soOldGoalsStillDraw() = runTest(dispatcher) {
        // N135: every goal written before kinds existed was one number, which is exactly a target.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.weightGoal).isEqualTo(WeightGoal.Target(80_000L))
    }

    @Test
    fun theDerivedRate_followsTheGoal_andTheWeightTheLifterIsNow() = runTest(dispatcher) {
        // A lose goal on an 80 kg lifter: 0.65% of the body a week is 520 g, and losing is negative —
        // the sign the energy adjustment reads its direction from.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.LOSE.name),
            body = listOf(measurement(at = now, weight = 80_000L)),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.weightGoal).isEqualTo(WeightGoal.Direction(gain = false))
        assertThat(viewModel.uiState.value.rateTarget).isWithin(0.001).of(-520.0)
        assertThat(viewModel.uiState.value.rateBand).isNotNull()
        assertThat(viewModel.uiState.value.rateBand!!.start).isWithin(0.001).of(-640.0)
        assertThat(viewModel.uiState.value.rateBand!!.endInclusive).isWithin(0.001).of(-400.0)
    }

    @Test
    fun aGainGoal_derivesItsOwnFasterThanLossRate() = runTest(dispatcher) {
        // N149: 0.35% of 80 kg is 280 g a week, inside the 0.25–0.5% gain band.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.GAIN.name),
            body = listOf(measurement(at = now, weight = 80_000L)),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.rateTarget).isWithin(0.001).of(280.0)
        assertThat(viewModel.uiState.value.rateBand!!.start).isWithin(0.001).of(200.0)
        assertThat(viewModel.uiState.value.rateBand!!.endInclusive).isWithin(0.001).of(400.0)
    }

    @Test
    fun aTargetGoal_carriesItsDateOrItsReachedState() = runTest(dispatcher) {
        // N151: a target at 75 kg reads a date; one within the goal tolerance of the current 80 kg reads reached.
        val away = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 75_000.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.TARGET.name),
            body = listOf(measurement(at = now, weight = 80_000L)),
        )
        observe(away)
        advanceUntilIdle()
        assertThat(away.uiState.value.targetDate).isNotNull()
        assertThat(away.uiState.value.targetReached).isFalse()

        val reached = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_500.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.TARGET.name),
            body = listOf(measurement(at = now, weight = 80_000L)),
        )
        observe(reached)
        advanceUntilIdle()
        assertThat(reached.uiState.value.targetDate).isNull()
        assertThat(reached.uiState.value.targetReached).isTrue()
        assertThat(reached.uiState.value.rateTarget).isNull()
        assertThat(reached.uiState.value.rateBand).isNull()
    }

    @Test
    fun aGoalWithNoWeighInBehindIt_hasNoRateRatherThanAnInventedOne() = runTest(dispatcher) {
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.LOSE.name),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.rateTarget).isNull()
    }

    @Test
    fun aMaintenanceGoal_leavesTheRateUnset_andKeepsItsWeightForTheChart() = runTest(dispatcher) {
        // A corridor is the goal, so there is no rate to measure an adjustment against — and the weight it
        // holds is still a level the chart can draw.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.MAINTAIN.name),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.weightGoal).isEqualTo(WeightGoal.Maintain(80_000L))
        assertThat(viewModel.uiState.value.rateTarget).isNull()
        assertThat(viewModel.uiState.value.goal).isEqualTo(80_000.0)
    }

    @Test
    fun theOpenWeightGoalsStart_reachesTheState() = runTest(dispatcher) {
        // N137: the live verdict reads the period the goal covers, so the screen needs its beginning. A weight
        // from before it is another body's, and the energy section must not fit it.
        val start = Instant.parse("2026-10-01T00:00:00Z")
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goalRepository = FakeGoalRepository(
                current = mapOf(
                    "BODY:WEIGHT" to GoalPeriod(
                        id = "g",
                        startedAt = start,
                        kind = WeightGoalKind.MAINTAIN.name,
                        value = 90_000.0,
                    ),
                ),
            ),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.weightGoalStart).isEqualTo(start)
    }

    @Test
    fun anUndatedGoal_hasNoStart_forTheVerdictToClipTo() = runTest(dispatcher) {
        // The undated first period (B232) has no beginning the app can know, so the verdict keeps the whole
        // series rather than inventing a boundary that would discard readings.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.MAINTAIN.name),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.weightGoalStart).isNull()
    }

    @Test
    fun aDirectionGoal_leavesTheChartWithNoLine() = runTest(dispatcher) {
        // N135's rule: the app never manufactures an end weight the lifter did not state, so there is no
        // level to draw — only the direction, which the rate carries.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WEIGHT" to 80_000.0),
            goalKinds = mapOf("BODY:WEIGHT" to WeightGoalKind.LOSE.name),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.goal).isNull()
    }

    @Test
    fun choosingSeries_recordsThemNewestFirst_andStopsAtThree() = runTest(dispatcher) {
        // N212: the recents row is what was actually read, newest first, capped so it stays a shortcut. Only
        // an explicit choice records, and re-choosing moves a series to the front without a twin.
        val settings = FakeSettingsRepository(StatisticsRange(RangeKind.ALL))
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        val weight = MetricKey.Body(BodyMetric.WEIGHT)
        val fat = MetricKey.Body(BodyMetric.BODY_FAT)
        val muscle = MetricKey.Body(BodyMetric.MUSCLE)
        val rpe = MetricKey.Workout(com.example.androidapp.domain.model.TrendMetric.RPE)
        viewModel.onSelectMetric(weight)
        viewModel.onSelectMetric(fat)
        viewModel.onSelectMetric(muscle)
        viewModel.onSelectMetric(rpe)
        viewModel.onSelectMetric(weight)
        advanceUntilIdle()

        assertThat(settings.recent.value).containsExactly(weight.id, rpe.id, muscle.id).inOrder()
        assertThat(viewModel.uiState.value.recentSeries).containsExactly(
            StatisticsSelection(weight),
            StatisticsSelection(rpe),
            StatisticsSelection(muscle),
        ).inOrder()
    }

    @Test
    fun favouriteToggle_pinsAndUnpinsTheCurrentSeries() = runTest(dispatcher) {
        val settings = FakeSettingsRepository(StatisticsRange(RangeKind.ALL))
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        val weight = MetricKey.Body(BodyMetric.WEIGHT)
        viewModel.onSelectMetric(weight)
        viewModel.onToggleFavourite()
        advanceUntilIdle()

        assertThat(settings.favourite.value).containsExactly(weight.id)
        assertThat(viewModel.uiState.value.favouriteSeries)
            .containsExactly(StatisticsSelection(weight))

        viewModel.onToggleFavourite()
        advanceUntilIdle()

        assertThat(settings.favourite.value).isEmpty()
        assertThat(viewModel.uiState.value.favouriteSeries).isEmpty()
    }

    @Test
    fun pinningTheCurrentSeries_writesNoRecentsEntryOfItsOwn() = runTest(dispatcher) {
        // N380: a pin is its own record. The default series is not a recent — only an explicit choice is
        // recorded (N212) — so pinning here proves the pin adds nothing to Latest; the row is decided by
        // filtering at the draw, which is what lets an unpinned series that *was* read come back.
        val settings = FakeSettingsRepository(StatisticsRange(RangeKind.ALL))
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onToggleFavourite()
        advanceUntilIdle()

        assertThat(settings.recent.value).isEmpty()
        assertThat(viewModel.uiState.value.recentSeries).isEmpty()
        assertThat(viewModel.uiState.value.favouriteSeries)
            .containsExactly(viewModel.uiState.value.selection)
    }

    @Test
    fun theSixthFavourite_dropsTheOldestRatherThanTheNewPin() = runTest(dispatcher) {
        val settings = FakeSettingsRepository(StatisticsRange(RangeKind.ALL))
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        val weights = BodyMetric.entries.take(6)
        weights.forEach { metric ->
            viewModel.onSelectMetric(MetricKey.Body(metric))
            viewModel.onToggleFavourite()
            advanceUntilIdle()
        }

        assertThat(settings.favourite.value).containsExactly(
            *weights.drop(1).map { MetricKey.Body(it).id }.toTypedArray(),
        ).inOrder()
        assertThat(viewModel.uiState.value.favouriteSeries).containsExactly(
            *weights.drop(1).map { StatisticsSelection(MetricKey.Body(it)) }.toTypedArray(),
        ).inOrder()
    }

    @Test
    fun aFavouriteLiftSeries_keepsItsLift() = runTest(dispatcher) {
        val bench = lift(id = "bench", name = "Bench Press")
        val settings = FakeSettingsRepository(StatisticsRange(RangeKind.ALL))
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(bench),
            settings = settings,
        )
        observe(viewModel)
        advanceUntilIdle()

        val volume = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)
        viewModel.onSelectMetric(volume)
        viewModel.onSelectExercise("bench")
        viewModel.onToggleFavourite()
        advanceUntilIdle()

        assertThat(settings.favourite.value).containsExactly("EXERCISE:VOLUME|bench")
        assertThat(viewModel.uiState.value.favouriteSeries).containsExactly(
            StatisticsSelection(volume, "bench"),
        )
    }

    @Test
    fun theFavouriteReader_dropsUnknownAndLiftlessEntries() = runTest(dispatcher) {
        val settings = FakeSettingsRepository(
            initial = StatisticsRange(RangeKind.ALL),
            initiallyFavourite = listOf(
                "NOPE",
                "EXERCISE:VOLUME",
                "BODY:WEIGHT",
                "BODY:WEIGHT",
            ),
        )
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.favouriteSeries).containsExactly(
            StatisticsSelection(MetricKey.Body(BodyMetric.WEIGHT)),
        )
    }

    @Test
    fun aLiftSeries_recordsItsLift_andTheChipRestoresIt() = runTest(dispatcher) {
        // B226: an Exercise series is the metric **and** the lift; storing the metric alone made two lifts'
        // volume one chip and brought back whichever lift happened to be selected.
        val bench = lift(id = "bench", name = "Bench Press")
        val squat = lift(id = "squat", name = "Back Squat")
        val settings = FakeSettingsRepository(StatisticsRange(RangeKind.ALL))
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            lifts = listOf(bench, squat),
            settings = settings,
        )
        observe(viewModel)
        advanceUntilIdle()

        val volume = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)
        viewModel.onSelectMetric(volume)
        advanceUntilIdle()
        assertThat(settings.recent.value).isEmpty()

        viewModel.onSelectExercise("bench")
        viewModel.onSelectExercise("squat")
        advanceUntilIdle()

        assertThat(settings.recent.value).containsExactly(
            "EXERCISE:VOLUME|squat",
            "EXERCISE:VOLUME|bench",
        ).inOrder()
        assertThat(viewModel.uiState.value.recentSeries).containsExactly(
            StatisticsSelection(volume, "squat"),
            StatisticsSelection(volume, "bench"),
        ).inOrder()

        viewModel.onSelectMetric(MetricKey.Body(BodyMetric.WEIGHT))
        viewModel.onSelectRecent(StatisticsSelection(volume, "bench"))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.selection).isEqualTo(StatisticsSelection(volume, "bench"))
        assertThat(settings.recent.value).containsExactly(
            "EXERCISE:VOLUME|bench",
            "BODY:WEIGHT",
            "EXERCISE:VOLUME|squat",
        ).inOrder()
    }

    @Test
    fun theRecentsReader_dropsUnknownAndLiftlessEntries_andDedupes() = runTest(dispatcher) {
        // A stored entry this build cannot offer must not draw a chip that selects nothing; the old N212
        // format stored an Exercise metric with no lift, and that is not a series (B226).
        val settings = FakeSettingsRepository(
            initial = StatisticsRange(RangeKind.ALL),
            initiallyRecent = listOf(
                "NOPE",
                "EXERCISE:VOLUME",
                "BODY:WEIGHT",
                "BODY:WEIGHT",
                "BODY:BODY_FAT",
                "BODY:MUSCLE",
                "WORKOUT:RPE",
            ),
        )
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.recentSeries).containsExactly(
            StatisticsSelection(MetricKey.Body(BodyMetric.WEIGHT)),
            StatisticsSelection(MetricKey.Body(BodyMetric.BODY_FAT)),
            StatisticsSelection(MetricKey.Body(BodyMetric.MUSCLE)),
        ).inOrder()
    }

    @Test
    fun aRecentLiftTheLibraryNoLongerHolds_isDroppedOnSelection() = runTest(dispatcher) {
        // B226: a chip is a stored memory, not a promise the lift is still there; selecting a missing one
        // must leave the metric and ask for a lift, not hold an id the picker cannot show.
        val volume = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)
        val settings = FakeSettingsRepository(
            initial = StatisticsRange(RangeKind.ALL),
            initiallyRecent = listOf("EXERCISE:VOLUME|gone"),
        )
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSelectRecent(StatisticsSelection(volume, "gone"))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.selection).isEqualTo(StatisticsSelection(volume, null))
    }

    @Test
    fun aPinchNarrowsTheWindowAroundThePointPinched() = runTest(dispatcher) {
        // N213. Seven days on screen and ten days of readings: halving around the middle leaves four days,
        // shifted so the point under the fingers stays under them.
        val today = now.atZone(ZoneId.systemDefault()).toLocalDate()
        val range = StatisticsRange(RangeKind.LAST_7_DAYS)
        val settings = FakeSettingsRepository(range)
        val body = (0..9).map { daysAgo ->
            measurement(at = now.minusSeconds(daysAgo * 86_400L), weight = 80_000L + daysAgo)
        }
        val viewModel = viewModel(range = range, body = body, settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onPinch(scale = 2f, focus = 0.5f)
        advanceUntilIdle()

        val stored = settings.stored.value
        assertThat(stored.kind).isEqualTo(RangeKind.CUSTOM)
        assertThat(stored.from).isEqualTo(today.minusDays(5))
        assertThat(stored.to).isEqualTo(today.minusDays(2))
    }

    @Test
    fun aPinchOutWidensToTheReadings_andStopsThere() = runTest(dispatcher) {
        // Zooming out may leave the range that was chosen — the point is to see more — but never the data.
        val today = now.atZone(ZoneId.systemDefault()).toLocalDate()
        val range = StatisticsRange(RangeKind.LAST_7_DAYS)
        val settings = FakeSettingsRepository(range)
        val body = (0..9).map { daysAgo ->
            measurement(at = now.minusSeconds(daysAgo * 86_400L), weight = 80_000L + daysAgo)
        }
        val viewModel = viewModel(range = range, body = body, settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onPinch(scale = 0.5f, focus = 0.5f)
        advanceUntilIdle()

        assertThat(settings.stored.value.from).isEqualTo(today.minusDays(9))
        assertThat(settings.stored.value.to).isEqualTo(today)
    }

    @Test
    fun aPinchInStopsAtTwoDays_andAFewReadingsMeanNoPinch() = runTest(dispatcher) {
        val today = now.atZone(ZoneId.systemDefault()).toLocalDate()
        val range = StatisticsRange(RangeKind.CUSTOM, from = today.minusDays(3), to = today)
        val settings = FakeSettingsRepository(range)
        val body = (0..9).map { daysAgo ->
            measurement(at = now.minusSeconds(daysAgo * 86_400L), weight = 80_000L + daysAgo)
        }
        val viewModel = viewModel(range = range, body = body, settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onPinch(scale = 10f, focus = 0.5f)
        advanceUntilIdle()

        val stored = settings.stored.value
        assertThat(java.time.temporal.ChronoUnit.DAYS.between(stored.from, stored.to)).isEqualTo(1)

        // One reading cannot define a window, so the gesture leaves the range alone.
        val one = viewModel(
            range = StatisticsRange(RangeKind.LAST_7_DAYS),
            body = listOf(measurement(at = now, weight = 80_000L)),
            settings = FakeSettingsRepository(StatisticsRange(RangeKind.LAST_7_DAYS)),
        )
        observe(one)
        advanceUntilIdle()
        one.onPinch(scale = 2f, focus = 0.5f)
        advanceUntilIdle()
        assertThat(one.uiState.value.range.kind).isEqualTo(RangeKind.LAST_7_DAYS)
    }

    @Test
    fun aPinchOnASparseWindow_anchorsOnThePlottedSpan_notTheWindow() = runTest(dispatcher) {
        // B227: the figure's axis spans the readings, not the range's empty ends. Three consecutive weigh-ins
        // inside a seven-day window: a centre pinch is on yesterday, and a 2x pinch leaves the two days around
        // it, not a window four days earlier that drops both.
        val today = now.atZone(ZoneId.systemDefault()).toLocalDate()
        val range = StatisticsRange(RangeKind.LAST_7_DAYS)
        val settings = FakeSettingsRepository(range)
        val body = (0..2).map { daysAgo ->
            measurement(at = now.minusSeconds(daysAgo * 86_400L), weight = 80_000L + daysAgo)
        }
        val viewModel = viewModel(range = range, body = body, settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onPinch(scale = 2f, focus = 0.5f)
        advanceUntilIdle()

        val stored = settings.stored.value
        assertThat(stored.kind).isEqualTo(RangeKind.CUSTOM)
        assertThat(stored.from).isEqualTo(today.minusDays(2))
        assertThat(stored.to).isEqualTo(today.minusDays(1))
    }

    @Test
    fun aPinchThatWouldLeaveOneReading_isRefused() = runTest(dispatcher) {
        // B227: the left edge of a sparse chart would otherwise produce a two-day window with a single
        // reading, and the figure would disappear while the range row said Custom.
        val range = StatisticsRange(RangeKind.LAST_7_DAYS)
        val settings = FakeSettingsRepository(range)
        val body = listOf(
            measurement(at = now.minusSeconds(3 * 86_400L), weight = 80_000L),
            measurement(at = now, weight = 79_000L),
        )
        val viewModel = viewModel(range = range, body = body, settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onPinch(scale = 2f, focus = 0f)
        advanceUntilIdle()

        assertThat(settings.stored.value.kind).isEqualTo(RangeKind.LAST_7_DAYS)
        assertThat(viewModel.uiState.value.range.kind).isEqualTo(RangeKind.LAST_7_DAYS)
    }

    @Test
    fun aPinchWriteThatFails_isReported_andTheWindowReverts() = runTest(dispatcher) {
        // B229: a failed settings commit used to be dropped and the pending window cleared, so the chart
        // silently went back to the old one with no message.
        val range = StatisticsRange(RangeKind.LAST_7_DAYS)
        val settings = FakeSettingsRepository(range).apply { failRangeWrites = true }
        val body = (0..9).map { daysAgo ->
            measurement(at = now.minusSeconds(daysAgo * 86_400L), weight = 80_000L + daysAgo)
        }
        val viewModel = viewModel(range = range, body = body, settings = settings)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onPinch(scale = 2f, focus = 0.5f)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.settingsError).isNotNull()
        assertThat(viewModel.uiState.value.range.kind).isEqualTo(RangeKind.LAST_7_DAYS)
        assertThat(settings.stored.value.kind).isEqualTo(RangeKind.LAST_7_DAYS)

        viewModel.onDismissSettingsError()
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.settingsError).isNull()
    }

    @Test
    fun aGoalForAnotherMetric_isNotShown() = runTest(dispatcher) {
        // Otherwise a target set for bodyweight would draw a line across a chart of volume.
        val viewModel = viewModel(
            range = StatisticsRange(RangeKind.ALL),
            goals = mapOf("BODY:WAIST" to 800.0),
        )
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.goal).isNull()
    }

    @Test
    fun theAllRange_stillCountsRecords() = runTest(dispatcher) {
        // "All" has no window, and that used to end the flow early — so the tile showed a permanent dash on
        // the one range where a lifetime count means most. Unbounded is a range the query can express.
        val statistics = FakeStatisticsRepository(sessions = emptyList(), records = 7)
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), statistics = statistics)
        observe(viewModel)
        advanceUntilIdle()

        assertThat(statistics.asked).isTrue()
        assertThat(viewModel.uiState.value.overview.personalRecords).isEqualTo(7)
    }

    @Test
    fun theRecentRecordsFlow_reachesTheTimelineState() = runTest(dispatcher) {
        // N290/B390: the timeline is fed by the repository, not by a state field a screen has to fill.
        val event = RecordEvent.Load(
            exerciseName = "Back squat",
            performedAt = Instant.parse("2026-10-04T10:00:00Z"),
            zoneOffsetMinutes = 0,
            weightUnit = null,
            weightGrams = 100_000L,
            reps = 5,
        )
        val statistics = FakeStatisticsRepository(
            sessions = emptyList(),
            records = 1,
            recentRecords = listOf(event),
        )
        val viewModel = viewModel(range = StatisticsRange(RangeKind.ALL), statistics = statistics)
        observe(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.records).containsExactly(event)
    }

    @Test
    fun aWindowedRange_countsRecordsToo() = runTest(dispatcher) {
        // The ordinary case, kept honest beside the new one.
        val statistics = FakeStatisticsRepository(sessions = emptyList(), records = 3)
        val viewModel = viewModel(range = StatisticsRange(RangeKind.LAST_7_DAYS), statistics = statistics)
        observe(viewModel)
        advanceUntilIdle()

        assertThat(statistics.asked).isTrue()
        assertThat(viewModel.uiState.value.overview.personalRecords).isEqualTo(3)
    }
}

private class FakeSettingsRepository(
    initial: StatisticsRange = StatisticsRange(),
    initiallyRecent: List<String> = emptyList(),
    initiallyFavourite: List<String> = emptyList(),
) : SettingsRepository {
    val stored = MutableStateFlow(initial)

    /** A range write can fail (B229); the fake only fails when a test asks it to. */
    var failRangeWrites = false
    override fun observeDefaultRestSeconds(): Flow<Int> = flowOf(45)
    override suspend fun setDefaultRestSeconds(seconds: Int): DataResult<Unit> = DataResult.Success(Unit)
    override fun observeRestCueEnabled(): Flow<Boolean> = flowOf(true)
    override suspend fun setRestCueEnabled(enabled: Boolean): DataResult<Unit> = DataResult.Success(Unit)
    override fun observeKeepScreenOn(): Flow<Boolean> = flowOf(true)
    override suspend fun setKeepScreenOn(enabled: Boolean): DataResult<Unit> = DataResult.Success(Unit)
    override fun observeRestTimerEnabled(): Flow<Boolean> = flowOf(true)
    override suspend fun setRestTimerEnabled(enabled: Boolean): DataResult<Unit> =
        DataResult.Success(Unit)

    override fun observeWeightUnit(): Flow<WeightUnit> = flowOf(WeightUnit.KILOGRAMS)

    override suspend fun setWeightUnit(unit: WeightUnit): DataResult<Unit> = DataResult.Success(Unit)
    override fun observeDeloadSuggestionWeeks(): Flow<Int> = flowOf(0)
    override suspend fun setDeloadSuggestionWeeks(weeks: Int): DataResult<Unit> = DataResult.Success(Unit)
    override fun observeProgressionMode(): Flow<ProgressionMode> = flowOf(ProgressionMode.SUGGEST)
    override suspend fun setProgressionMode(mode: ProgressionMode): DataResult<Unit> =
        DataResult.Success(Unit)
    override fun observeStatisticsRange(): Flow<StatisticsRange> = stored
    override suspend fun setStatisticsRange(range: StatisticsRange): DataResult<Unit> {
        if (failRangeWrites) {
            return DataResult.Failure(DataError.Storage(IllegalStateException("the range was not stored")))
        }
        stored.value = range
        return DataResult.Success(Unit)
    }

    /** The recents the screen wrote (N212, B226), newest first. */
    val recent = MutableStateFlow(initiallyRecent)
    override fun observeRecentSeries(): Flow<List<String>> = recent
    override suspend fun setRecentSeries(entries: List<String>): DataResult<Unit> {
        recent.value = entries
        return DataResult.Success(Unit)
    }

    /** The favourites the screen wrote. */
    val favourite = MutableStateFlow(initiallyFavourite)
    override fun observeFavouriteSeries(): Flow<List<String>> = favourite
    override suspend fun setFavouriteSeries(entries: List<String>): DataResult<Unit> {
        favourite.value = entries
        return DataResult.Success(Unit)
    }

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

private class FakeStatisticsRepository(
    private val sessions: List<WorkoutSummary>,
    private val records: Int?,
    /** What the plans prescribe, when a test is about that (ROADMAP N39). */
    private val planTargets: List<PlanTarget> = emptyList(),
    /** The record moments the timeline reads (N290). */
    private val recentRecords: List<RecordEvent> = emptyList(),
) : StatisticsRepository {
    /** Whether the count was asked for at all — the distinction the "All" range used to lose. */
    var asked = false
        private set

    /** The ids the plan lines were read for (B143), so a family selection can be asserted. */
    var planIdsAsked: List<String>? = null
        private set

    override fun observeWorkoutSummaries(): Flow<List<WorkoutSummary>> = flowOf(sessions)

    /** The plans' targets (ROADMAP N39): the fake holds none unless a test says so. */
    override fun observePlanTargets(exerciseIds: List<String>): Flow<List<PlanTarget>> {
        planIdsAsked = exerciseIds
        return flowOf(planTargets)
    }

    override fun observeRecentRecords(limit: Int): Flow<List<RecordEvent>> = flowOf(recentRecords)

    override fun observeWorkingSetsIn(
        from: Instant,
        toExclusive: Instant,
    ): Flow<DataResult<List<ExerciseWorkingSets>>> = flowOf(DataResult.Success(emptyList()))

    override suspend fun countRecordsIn(from: Instant, to: Instant): DataResult<Int> {
        asked = true
        return DataResult.Success(records ?: 0)
    }
}

private class FakeTrendsRepository(
    private val points: List<TrendPoint> = emptyList(),
    private val exercisePoints: List<ExerciseTrendPoint> = emptyList(),
) : TrendsRepository {
    /** A failed per-lift read, when a test is about B460. */
    var exerciseFailure: DataError? = null
    var askedFor: List<String>? = null
        private set

    override fun observeTrends(limit: Int): Flow<DataResult<List<TrendPoint>>> =
        flowOf(DataResult.Success(points))

    /** The stall rule's read (ROADMAP N237), which this screen never asks for. */
    override suspend fun templateSessions(
        templateId: String,
        limit: Int,
    ): DataResult<List<TemplateSession>> = DataResult.Success(emptyList())

    /** The session prescriptions (B471); this screen never asks for them either. */
    override suspend fun prescriptions(
        sessionExerciseIds: List<String>,
    ): DataResult<Map<String, List<com.example.androidapp.domain.model.ProgressionPlanSet>>> =
        DataResult.Success(emptyMap())

    override fun observeExerciseTrends(
        exerciseIds: List<String>,
        limit: Int,
    ): Flow<DataResult<List<ExerciseTrendPoint>>> {
        askedFor = exerciseIds
        return exerciseFailure?.let { flowOf(DataResult.Failure(it)) }
            ?: flowOf(DataResult.Success(exercisePoints))
    }
}

private class FakeMeasurementRepository(
    private val entries: List<BodyMeasurement>,
) : MeasurementRepository {
    override fun observeAll(): Flow<List<BodyMeasurement>> = flowOf(entries)
    override suspend fun save(measurement: BodyMeasurement): DataResult<Unit> = DataResult.Success(Unit)
    override suspend fun delete(id: String): DataResult<Unit> = DataResult.Success(Unit)
    override suspend fun restore(id: String): DataResult<Unit> = DataResult.Success(Unit)

    /** This screen never logs a set, so nothing calls the day-weight write (B255). */
    override suspend fun setDailyWeight(at: Instant, grams: Long): DataResult<Unit> = DataResult.Success(Unit)

    /** N219: this screen never logs a set, so the newest weight is whatever the fake was seeded with. */
    override suspend fun latestWeight(): DataResult<LatestWeight?> =
        DataResult.Success(
            entries.filter { it.weightGrams != null }.maxByOrNull { it.measuredAt }
                ?.let { LatestWeight(grams = it.weightGrams!!, at = it.measuredAt) },
        )

    /** Statistics never runs the workout gate, so there is no day to read (N377). */
    override suspend fun latestDailyAtOrBefore(at: Instant): DataResult<BodyMeasurement?> =
        DataResult.Success(null)
}

private class FakeExerciseRepository(
    private val lifts: List<Exercise>,
    private val lastTrained: Map<String, Instant> = emptyMap(),
) : ExerciseRepository {
    /** A failed library read, when a test is about B460. */
    var failureResult: DataError? = null

    /** A failed last-trained read, when a test is about the picker's alphabetical fallback (N394). */
    var lastTrainedFailure: DataError? = null

    override fun observeExercises(): Flow<DataResult<List<Exercise>>> =
        failureResult?.let { flowOf(DataResult.Failure(it)) } ?: flowOf(DataResult.Success(lifts))

    override suspend fun getExercise(id: String): DataResult<Exercise?> =
        DataResult.Success(lifts.firstOrNull { it.id == id })

    override suspend fun createCustomExercise(name: String): DataResult<Exercise> =
        DataResult.Failure(DataError.Invalid("not used here"))

    override suspend fun createCategory(name: String): DataResult<Exercise> =
        DataResult.Failure(DataError.Invalid("not used here"))

    // The library's last-trained read orders the lift picker rather than being part of the screen (N394).
    override fun observeLastTrained(): Flow<DataResult<Map<String, Instant>>> =
        lastTrainedFailure?.let { flowOf(DataResult.Failure(it)) }
            ?: flowOf(DataResult.Success(lastTrained))

    override suspend fun getAllIncludingDeleted(): DataResult<List<Exercise>> =
        DataResult.Success(lifts)

    override suspend fun updateExercise(exercise: Exercise): DataResult<Unit> = DataResult.Success(Unit)

    override suspend fun mergeExercises(
        sourceId: String,
        survivorId: String,
    ): DataResult<MergeSummary> = DataResult.Failure(DataError.NotFound)

    override suspend fun sessionCounts(): DataResult<Map<String, Int>> = DataResult.Success(emptyMap())
}

/** The goal history these tests write to and read from (ROADMAP N137). */
private class FakeGoalRepository(
    current: Map<String, GoalPeriod> = emptyMap(),
) : GoalRepository {
    val periods = MutableStateFlow(current.mapValues { (_, period) -> listOf(period) })

    override fun observeCurrent(): Flow<Map<String, GoalPeriod>> =
        periods.map { all -> all.mapValues { (_, rows) -> rows.last() } }

    override fun observePeriods(metricId: String): Flow<List<GoalPeriod>> =
        periods.map { it[metricId].orEmpty() }

    override suspend fun savePeriod(
        metricId: String,
        id: String?,
        start: LocalDate?,
        end: LocalDate?,
        goal: WeightGoal?,
    ): DataResult<Unit> {
        open(metricId, goal?.kind()?.name, goal?.statedWeightGrams()?.toDouble())
        return DataResult.Success(Unit)
    }

    override suspend fun setLevelGoal(metricId: String, value: Double?): DataResult<Unit> {
        open(metricId, kind = null, value = value)
        return DataResult.Success(Unit)
    }

    override suspend fun removePeriod(id: String): DataResult<Unit> {
        periods.value = periods.value.mapValues { (_, rows) -> rows.filterNot { it.id == id } }
        return DataResult.Success(Unit)
    }

    override suspend fun restorePeriod(metricId: String, period: GoalPeriod): DataResult<Unit> {
        periods.value = periods.value + (metricId to periods.value[metricId].orEmpty() + period)
        return DataResult.Success(Unit)
    }

    private fun open(metricId: String, kind: String?, value: Double?) {
        periods.value = periods.value + (
            metricId to (
                periods.value[metricId].orEmpty() +
                    GoalPeriod(
                        id = "p${periods.value.values.sumOf { it.size }}",
                        startedAt = null,
                        kind = kind,
                        value = value,
                    )
                )
            )
    }
}
