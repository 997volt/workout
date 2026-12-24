package com.example.androidapp.ui.statistics

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.R
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Exercise
import com.example.androidapp.domain.model.ExerciseTrendMetric
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.PlanTarget
import com.example.androidapp.domain.model.RangeKind
import com.example.androidapp.domain.model.RecordEvent
import com.example.androidapp.domain.model.RowKind
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.StatisticsRange
import com.example.androidapp.domain.model.TrendMetric
import com.example.androidapp.domain.model.WeightGoal
import com.example.androidapp.domain.repository.GoalPeriod
import com.example.androidapp.ui.components.LocalWeightUnit
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.statistics.chart.INLINE_CHART_MAX_HEIGHT
import com.example.androidapp.ui.theme.AndroidAppTheme
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** What the Statistics screen offers (ROADMAP N35). */
@RunWith(AndroidJUnit4::class)
class StatisticsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val series = MetricSeries(
        key = MetricKey.Body(BodyMetric.WEIGHT),
        readings = listOf(
            MetricReading(Instant.parse("2026-09-01T08:00:00Z"), 83_000.0),
            MetricReading(Instant.parse("2026-09-15T08:00:00Z"), 82_000.0),
        ),
    )

    @Test
    fun theScaleReadsAlongTheFigure_ratherThanStackingAtItsTop() {
        // B259: the gutter asked for fillMaxHeight() inside a scrollable page, where the height constraint is
        // infinite and the modifier resolves to wrap-content — so the row took its height from the canvas and
        // the three numbers sat in a line at the top, naming no height at all.
        setScreen()

        val figure = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART).getUnclippedBoundsInRoot()
        val figureHeight = figure.bottom - figure.top
        val top = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MAX)
            .getUnclippedBoundsInRoot().top
        val foot = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MIN)
            .getUnclippedBoundsInRoot().top

        assertWithMessage("the numbers are spread down the figure, not gathered at its top")
            .that(foot - top)
            .isGreaterThan(figureHeight / 2f)
        assertWithMessage("and the smallest one sits at the figure's foot")
            .that(foot)
            .isGreaterThan(figure.top + figureHeight * 0.75f)
    }

    private val collapsedReadings: String
        get() = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.statistics_readings_collapsed)

    private val expandedReadings: String
        get() = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.statistics_readings_expanded)

    private fun setScreen(
        state: StatisticsUiState = StatisticsUiState(
            isLoading = false,
            range = StatisticsRange(RangeKind.LAST_MONTH),
            overview = StatisticsOverview(sessions = 12, volumeGrams = 96_000_000L, personalRecords = 4),
            series = series,
        ),
        onSelectRange: (StatisticsRange) -> Unit = {},
        onSelectMetric: (MetricKey) -> Unit = {},
        onSelectExercise: (String) -> Unit = {},
        onSelectRecent: (StatisticsSelection) -> Unit = {},
        onSelectFavourite: (StatisticsSelection) -> Unit = {},
        onToggleFavourite: () -> Unit = {},
        onPinch: (scale: Float, focus: Float) -> Unit = { _, _ -> },
        onOpenMeasurements: (() -> Unit)? = null,
        onOpenAdherence: (() -> Unit)? = null,
        onSetGoal: (Double?) -> Unit = {},
        onDismissSettingsError: () -> Unit = {},
        weightUnit: WeightUnit = WeightUnit.KILOGRAMS,
    ) {
        composeTestRule.setContent {
            AndroidAppTheme {
                CompositionLocalProvider(LocalWeightUnit provides weightUnit) {
                    StatisticsScreen(
                        state = state,
                        onSelectRange = onSelectRange,
                        onSelectMetric = onSelectMetric,
                        onSelectExercise = onSelectExercise,
                        onSelectRecent = onSelectRecent,
                        onSelectFavourite = onSelectFavourite,
                        onToggleFavourite = onToggleFavourite,
                        onPinch = onPinch,
                        onOpenMeasurements = onOpenMeasurements,
                        onOpenAdherence = onOpenAdherence,
                        onSetGoal = onSetGoal,
                        onDismissSettingsError = onDismissSettingsError,
                    )
                }
            }
        }
    }

    @Test
    fun theThreeNumbers_areTheOverview() {
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.OVERVIEW_SESSIONS).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.OVERVIEW_VOLUME).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.OVERVIEW_RECORDS).assertExists()
        composeTestRule.onNodeWithText("SESSIONS").assertExists()
    }

    @Test
    fun aFavouriteSeries_isATapAway_andTheStarTogglesIt() {
        val weight = StatisticsSelection(MetricKey.Body(BodyMetric.WEIGHT))
        var chosen: StatisticsSelection? = null
        var toggled = false
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                selection = weight,
                favouriteSeries = listOf(weight),
                series = series,
            ),
            onSelectFavourite = { chosen = it },
            onToggleFavourite = { toggled = true },
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.favouriteSeries(weight.recentTag())).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.FAVOURITE_TOGGLE).performClick()

        assertThat(chosen).isEqualTo(weight)
        assertThat(toggled).isTrue()
    }

    @Test
    fun theRecordsTimeline_isPartOfTheStatisticsPage() {
        // N290: the timeline is a section of this page rather than a destination of its own, so the page
        // draws the state it is given — the read that fills it is the ViewModel's.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                records = listOf(
                    RecordEvent.Load(
                        exerciseName = "Back squat",
                        performedAt = Instant.parse("2026-10-04T10:00:00Z"),
                        zoneOffsetMinutes = 0,
                        weightUnit = null,
                        weightGrams = 100_000L,
                        reps = 5,
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(RecordTimelineTags.TIMELINE).assertExists()
        composeTestRule.onNodeWithTag(RecordTimelineTags.row(0, 0)).assertExists()
    }

    @Test
    fun aRecordCountThatWasNotAsked_isADashRatherThanAZero() {
        // Zero would claim "you set no records", which is a different statement from "not counted".
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                overview = StatisticsOverview(sessions = 3, volumeGrams = 1_000L, personalRecords = null),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.OVERVIEW_RECORDS)
            .assertTextEquals("—")
    }

    @Test
    fun theRange_saysWhichIsSelected_andReportsAChoice() {
        // N197: three ranges stand out and the rest sit behind one control, so choosing a rare range is the
        // control and then the range.
        var chosen: StatisticsRange? = null
        setScreen(onSelectRange = { chosen = it })

        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.LAST_MONTH.name)).assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).assertIsNotSelected()

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.LAST_YEAR.name)).performClick()

        assertThat(chosen?.kind).isEqualTo(RangeKind.LAST_YEAR)
    }

    @Test
    fun theRecentSeries_areAShortcutAboveThePicker_withTheCurrentOneSelected() {
        // N212: the two or three series actually read, one tap away instead of a group and a search away,
        // and one of them reads as the series on screen. A per-lift series keeps its lift (B226).
        val weight = StatisticsSelection(metric = MetricKey.Body(BodyMetric.WEIGHT))
        val volume = StatisticsSelection(
            metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
            exerciseId = "bench",
        )
        val rpe = StatisticsSelection(
            metric = MetricKey.Workout(com.example.androidapp.domain.model.TrendMetric.RPE),
        )
        val bench = Exercise(
            id = "bench",
            name = "Bench Press",
            primaryMuscle = MuscleGroup.QUADS,
            secondaryMuscles = emptyList(),
            equipment = Equipment.BARBELL,
            movementPattern = MovementPattern.SQUAT,
            rowKind = RowKind.MOVEMENT,
        )
        var chosen: StatisticsSelection? = null
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(RangeKind.LAST_MONTH),
                selection = weight,
                recentSeries = listOf(weight, volume, rpe),
                lifts = listOf(bench),
                series = series,
            ),
            onSelectRecent = { chosen = it },
        )

        val recentTop = composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(weight.recentTag()))
            .assertIsSelected()
            .getUnclippedBoundsInRoot().top
        val pickerTop = composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC)
            .getUnclippedBoundsInRoot().top
        assertThat(recentTop).isLessThan(pickerTop)

        composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(volume.recentTag()))
            .assertIsNotSelected()
            .assertTextEquals("Volume · Bench Press")
            .performClick()

        assertThat(chosen).isEqualTo(volume)
    }

    @Test
    fun theRecentRow_waitsUntilThereAreTwoSeries() {
        // One chip repeating the picker's own label is not a shortcut.
        val weight = StatisticsSelection(metric = MetricKey.Body(BodyMetric.WEIGHT))
        setScreen(
            state = StatisticsUiState(isLoading = false, recentSeries = listOf(weight), series = series),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(weight.recentTag()))
            .assertDoesNotExist()
    }

    @Test
    fun aPinnedRecent_leavesTheLatestRow() {
        // N380: one series has one home. The same chip in both rows made one tap mean two things.
        val weight = StatisticsSelection(metric = MetricKey.Body(BodyMetric.WEIGHT))
        val muscle = StatisticsSelection(metric = MetricKey.Body(BodyMetric.MUSCLE))
        val rpe = StatisticsSelection(metric = MetricKey.Workout(TrendMetric.RPE))
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                selection = weight,
                recentSeries = listOf(weight, rpe, muscle),
                favouriteSeries = listOf(rpe),
                series = series,
            ),
        )

        // Two are left, so the row is up — and the pinned one is not among them.
        composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(weight.recentTag())).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(muscle.recentTag())).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(rpe.recentTag()))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Statistics.favouriteSeries(rpe.recentTag())).assertExists()
    }

    @Test
    fun unpinning_aRecent_bringsItBackWithoutAWrite() {
        // The stored recents are filtered at the draw, never rewritten: the older build that had no filter
        // left the store untouched too, which is why turning the pin off is the whole undo.
        val weight = StatisticsSelection(metric = MetricKey.Body(BodyMetric.WEIGHT))
        val volume = StatisticsSelection(metric = MetricKey.Workout(TrendMetric.RPE))
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                selection = weight,
                recentSeries = listOf(weight, volume),
                favouriteSeries = emptyList(),
                series = series,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(volume.recentTag())).assertExists()
    }

    @Test
    fun theLatestRow_hidesWhenPinningLeavesFewerThanTwo() {
        // The rule is about the row on screen, so it counts what the row would draw: pin one of two recents
        // and the row has nothing left to offer.
        val weight = StatisticsSelection(metric = MetricKey.Body(BodyMetric.WEIGHT))
        val volume = StatisticsSelection(metric = MetricKey.Workout(TrendMetric.RPE))
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                recentSeries = listOf(weight, volume),
                favouriteSeries = listOf(volume),
                series = series,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.recentSeries(weight.recentTag()))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Statistics.favouriteSeries(volume.recentTag())).assertExists()
    }

    @Test
    fun thePicker_canBeSearched_andSaysWhenNothingMatches() {
        // N198: the menu is every series the registry holds, so a word is the fastest way in.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_SEARCH).performTextInput("weight")

        composeTestRule.onNodeWithTag(TestTags.Statistics.metric(MetricKey.Body(BodyMetric.WEIGHT).id))
            .assertExists()
        val rpe = MetricKey.Workout(com.example.androidapp.domain.model.TrendMetric.RPE)
        composeTestRule.onNodeWithTag(TestTags.Statistics.metric(rpe.id)).assertDoesNotExist()

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_SEARCH).performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_SEARCH).performTextInput("zzz")

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_NO_MATCHES).assertExists()
    }

    @Test
    fun theSearchReachesAnotherGroup_andTheRowSaysWhichItIsIn() {
        // B210: the menu opens on the selected series' group, and the group chips narrow the browse list — but a
        // query is not scoped to the group on screen. "weight" from the per-lift list used to answer "nothing
        // matched", and the two *Left knee* entries were the same two words without a group to tell them apart.
        setScreen()
        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.metricGroupChoice(MetricGroup.EXERCISE.name))
            .performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_SEARCH).performTextInput("weight")

        composeTestRule.onNodeWithTag(TestTags.Statistics.metric(MetricKey.Body(BodyMetric.WEIGHT).id))
            .assertExists()
            // The chips wait while a query narrows, so the row itself has to name the group it came from.
            .assertTextContains("Body", substring = true)
        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_NO_MATCHES).assertDoesNotExist()
    }

    @Test
    fun thePicker_offersEveryGroup_andReportsAChoice() {
        // N199: one group's list is on screen at a time, so choosing a series is choosing its group and then
        // the series. The registry's own test proves the list is complete; this is about the picker showing it.
        var chosen: MetricKey? = null
        setScreen(onSelectMetric = { chosen = it })

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC).performClick()

        // The menu opens on the selected series' group — weight, from the state the screen was given — and a
        // series from another group is not on that list.
        val volume = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)
        composeTestRule.onNodeWithTag(TestTags.Statistics.metric(volume.id)).assertDoesNotExist()

        composeTestRule.onNodeWithTag(TestTags.Statistics.metricGroupChoice(MetricGroup.EXERCISE.name))
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.metric(volume.id)).performScrollTo().performClick()

        assertThat(chosen).isEqualTo(volume)
    }

    @Test
    fun thePicker_opensOnAGroup_andTheSitesSitBehindOneRow() {
        // N199: four group choices, then that group's own list; the twenty-four joint sites are one row
        // rather than twenty-four, at either level.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC).performClick()

        // The groups read in the enum's order, and the menu opens on the selected series' group.
        val tops = MetricGroup.entries.map { group ->
            composeTestRule.onNodeWithTag(TestTags.Statistics.metricGroupChoice(group.name))
                .assertExists()
                .getUnclippedBoundsInRoot()
                .top
        }
        assertThat(tops).isInOrder()
        val rpe = MetricKey.Workout(com.example.androidapp.domain.model.TrendMetric.RPE)
        composeTestRule.onNodeWithTag(TestTags.Statistics.metric(rpe.id)).assertDoesNotExist()

        // The workout group lists its own series and one row for the sites.
        composeTestRule.onNodeWithTag(TestTags.Statistics.metricGroupChoice(MetricGroup.WORKOUT.name))
            .performClick()
        composeTestRule.onNodeWithTag(
            TestTags.Statistics.metric(MetricKey.JointSite(Joint.KNEE, Side.LEFT).id),
        ).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_JOINT).performClick()

        // The site is two taps behind the row, and the per-lift twin stays in the other group's list.
        val workoutSite = TestTags.Statistics.metric(MetricKey.JointSite(Joint.KNEE, Side.LEFT).id)
        composeTestRule.onNodeWithTag(workoutSite).assertExists()
        // N205: the sites sit under their joint, so the list is a choice rather than a scroll.
        composeTestRule.onNodeWithTag(TestTags.Statistics.metricJointHeading(Joint.KNEE.name)).assertExists()
        composeTestRule.onNodeWithTag(
            TestTags.Statistics.metric(MetricKey.ExerciseJointSite(Joint.KNEE, Side.LEFT).id),
        ).assertDoesNotExist()

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_JOINT_BACK).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC_JOINT).assertExists()
    }

    @Test
    fun theTwoJointPainRows_sayWhichOneIsBySite() {
        // N412: a group has both its overall Joint pain series and the row that opens the joint sites.
        // The two used to read identically; the site row now says so.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.METRIC).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.metricGroupChoice(MetricGroup.EXERCISE.name))
            .performClick()

        composeTestRule.onAllNodesWithText("Joint pain").assertCountEquals(1)
        composeTestRule.onNodeWithText("Joint pain by site").assertExists()
    }

    @Test
    fun choosingCustom_asksForTheDatesBeforeItApplies() {
        // A chip that selected an unbounded window would make the chart look broken rather than empty, so
        // custom asks its question first and refuses to apply a window with one end.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.CUSTOM.name)).performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_FROM).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_TO).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_APPLY).assertIsNotEnabled()
    }

    @Test
    fun openingCustom_fromARollingRange_endsOnToday_andLeavesTheStartToPick() {
        // N379: "since August" is the window a lifter asks for, so the end is the day they already know.
        val today = LocalDate.of(2026, 10, 5)
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(RangeKind.LAST_MONTH),
                today = today,
                series = series,
            ),
        )

        openCustomRange()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_FROM)
            .assertTextContains(noDateLabel(), substring = true)
        // Read from the state's own day, not from the clock the test runs on.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_TO)
            .assertTextContains("Oct 5, 2026", substring = true)
        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_APPLY).assertIsNotEnabled()
    }

    @Test
    fun openingCustom_keepsAStoredStart() {
        // Reopening a window edits it rather than starting over: only the end is pre-filled.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(
                    kind = RangeKind.CUSTOM,
                    from = LocalDate.of(2026, 1, 10),
                    to = LocalDate.of(2026, 3, 20),
                ),
                today = LocalDate.of(2026, 10, 5),
                series = series,
            ),
        )

        openCustomRange()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_FROM)
            .assertTextContains("Jan 10, 2026", substring = true)
    }

    @Test
    fun aStartAfterToday_holdsApplyAndSaysWhichEndToMove() {
        // The kept start can be in the future — a window chosen ahead, or a clock that moved back — and then
        // the pre-filled end makes the pair reversed. The shared dialog's rule is the answer (N332).
        val today = LocalDate.of(2026, 10, 5)
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(
                    kind = RangeKind.CUSTOM,
                    from = today.plusDays(2),
                    to = today.plusDays(9),
                ),
                today = today,
                series = series,
            ),
        )

        openCustomRange()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_APPLY).assertIsNotEnabled()
        composeTestRule.onNodeWithText(orderRule()).assertExists()
    }

    /** Opens the More menu and takes Custom, the way the range row is driven in the tests above. */
    private fun openCustomRange() {
        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.CUSTOM.name)).performClick()
    }

    private fun noDateLabel(): String =
        ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.statistics_custom_no_date)

    private fun orderRule(): String =
        ApplicationProvider.getApplicationContext<Context>().getString(R.string.custom_range_order)

    @Test
    fun theOpenCustomRangeDialog_andItsPickedFromDate_surviveAStateRestore() {
        // B465/N323: the open flag and both picked dates were plain remember, so a rotation closed the
        // question and lost a half-chosen window. This half picks From; the other test picks To.
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent {
            AndroidAppTheme {
                StatisticsScreen(
                    state = StatisticsUiState(
                        isLoading = false,
                        range = StatisticsRange(
                            kind = RangeKind.CUSTOM,
                            from = java.time.LocalDate.of(2026, 1, 10),
                            to = java.time.LocalDate.of(2026, 3, 20),
                        ),
                        series = series,
                    ),
                    onSelectRange = {},
                    onSelectMetric = {},
                    onSelectExercise = {},
                    onSelectRecent = {},
                    onSelectFavourite = {},
                    onToggleFavourite = {},
                    onPinch = { _, _ -> },
                    onSetGoal = {},
                    onDismissSettingsError = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.CUSTOM.name)).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_FROM).performClick()
        composeTestRule.onNodeWithText("January 15, 2026", substring = true).performClick()
        composeTestRule.onNodeWithText("Save").performClick()

        tester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_FROM).assertExists()
        composeTestRule.onNodeWithText("Jan 15, 2026", substring = true).assertExists()
    }

    @Test
    fun theOpenCustomRangeDialog_andItsPickedToDate_surviveAStateRestore() {
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent {
            AndroidAppTheme {
                StatisticsScreen(
                    state = StatisticsUiState(
                        isLoading = false,
                        range = StatisticsRange(
                            kind = RangeKind.CUSTOM,
                            from = java.time.LocalDate.of(2026, 1, 10),
                            to = java.time.LocalDate.of(2026, 3, 20),
                        ),
                        // The end opens on today (N379), and the picker opens on the month of the day it
                        // starts from — so the day this test chooses has to be visible from here.
                        today = java.time.LocalDate.of(2026, 3, 20),
                        series = series,
                    ),
                    onSelectRange = {},
                    onSelectMetric = {},
                    onSelectExercise = {},
                    onSelectRecent = {},
                    onSelectFavourite = {},
                    onToggleFavourite = {},
                    onPinch = { _, _ -> },
                    onSetGoal = {},
                    onDismissSettingsError = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.CUSTOM.name)).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_TO).performClick()
        composeTestRule.onNodeWithText("March 25, 2026", substring = true).performClick()
        composeTestRule.onNodeWithText("Save").performClick()

        tester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CUSTOM_TO).assertExists()
        composeTestRule.onNodeWithText("Mar 25, 2026", substring = true).assertExists()
    }

    @Test
    fun customDates_areFormattedLikeEveryOtherDate_notAsIso() {
        // B373: the picker's days are UTC, but the label next to every other date in the app uses the
        // history formatter. A raw `2026-08-01` was the one visible date outside it.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(
                    kind = RangeKind.CUSTOM,
                    from = java.time.LocalDate.of(2026, 8, 1),
                    to = java.time.LocalDate.of(2026, 8, 31),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.CUSTOM.name)).performClick()

        composeTestRule.onNodeWithText("2026-08-01").assertDoesNotExist()
        composeTestRule.onNodeWithText("Aug 1, 2026", substring = true).assertExists()
    }

    @Test
    fun aCustomRange_saysSoInTheChips() {
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(
                    kind = RangeKind.CUSTOM,
                    from = java.time.LocalDate.of(2026, 8, 1),
                    to = java.time.LocalDate.of(2026, 8, 31),
                ),
            ),
        )

        // The control carries the active range's own name, so a window chosen from the menu is still said
        // on screen (N197).
        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.Statistics.range(RangeKind.LAST_MONTH.name)).assertIsNotSelected()
    }

    @Test
    fun aRangeBehindMore_isNamedWithoutTheWordLast_onTheRow_andInFullInTheMenu() {
        // The row says the window in the shortest form the control can carry: "Last" is understood from the
        // control, and the three common chips already drop it (N197). Six months read longer than any other
        // control in the row, so it is named the same way — while the menu, where there is room, keeps the
        // full name (a request in use).
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(RangeKind.LAST_6_MONTHS),
                series = series,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE)
            .assertIsSelected()
            .assertTextEquals("6 months")

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithText("Last 6 months").assertExists()
    }

    @Test
    fun aYearBehindMore_isAlsoNamedWithoutTheWordLast() {
        // B235: the six-month name was shortened but the year kept the word the row had dropped. The menu
        // keeps the full name, as it does for six months.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(RangeKind.LAST_YEAR),
                series = series,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE)
            .assertIsSelected()
            .assertTextEquals("1 year")

        composeTestRule.onNodeWithTag(TestTags.Statistics.RANGE_MORE).performClick()
        composeTestRule.onNodeWithText("Last year").assertExists()
    }

    @Test
    fun aTarget_isShownInTheMetricsOwnUnit_andEditable() {
        // Typed as 82 kilograms and reported as 82000 grams: the row shows what a person reads, and the
        // screen hands over what the app stores (ROADMAP N39).
        var reported: Double? = null
        var called = false
        setScreen(
            state = StatisticsUiState(isLoading = false, series = fatSeries(), goal = 1_800.0),
            onSetGoal = {
                called = true
                reported = it
            },
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_SET).performScrollTo()
        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_SET).assertTextEquals("180.0")

        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_SET).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_FIELD).performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_FIELD).performTextInput("18")
        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_CONFIRM).performClick()

        assertThat(called).isTrue()
        assertThat(reported).isEqualTo(180.0)
    }

    @Test
    fun clearingATarget_isOfferedOnlyWhenThereIsOne() {
        setScreen(state = StatisticsUiState(isLoading = false, series = fatSeries(), goal = 1_800.0))

        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_SET).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_CLEAR).assertExists()
    }

    @Test
    fun withNoTarget_theRowAsksForOne_ratherThanShowingZero() {
        // A target of zero would be a line along the bottom of every chart and a claim nobody made.
        setScreen(state = StatisticsUiState(isLoading = false, series = fatSeries()))

        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_SET).performScrollTo()

        composeTestRule.onNodeWithTag(TestTags.Statistics.GOAL_SET).assertTextEquals("Set a target")
    }

    @Test
    fun theMovingAveragePeriod_isConfigurable_andSaysWhichIsOn() {
        // Seven by default, which is the reading a daily weigh-in wants: the mean of the last week against the
        // noise of the days (N40).
        setScreen()

        // N211: one control names the window on screen, and the three windows are behind it.
        val control = composeTestRule.onNodeWithTag(TestTags.Statistics.MOVING_AVERAGE)
        control.performScrollTo().assertExists()
        control.assertTextContains(DAYS.toString(), substring = true)

        control.performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.movingAveragePeriod(14)).performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.MOVING_AVERAGE)
            .assertTextContains("14", substring = true)
    }

    @Test
    fun theMovingAverageWindow_sharesARowWithExpand() {
        // N222: the card reads figure, dates, actions. The window the average is taken over and the way into the
        // full-height view are its two "how much do I read" controls, so they cost one row between them.
        setScreen()

        val dates = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_FIRST_DATE)
            .getUnclippedBoundsInRoot()
        val picker = composeTestRule.onNodeWithTag(TestTags.Statistics.MOVING_AVERAGE)
            .getUnclippedBoundsInRoot()
        val expand = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPAND)
            .getUnclippedBoundsInRoot()

        assertThat(picker.top).isGreaterThan(dates.top)
        assertThat(picker.left).isLessThan(expand.left)
        assertWithMessage("one row: the two overlap vertically")
            .that(picker.top < expand.bottom && expand.top < picker.bottom)
            .isTrue()
    }

    @Test
    fun aQuantityMetric_anchorsItsAxisAtZero() {
        // The visible half of N38: a volume bar starts where volume starts, and the label says so. The bars
        // themselves are a canvas, which the app blanks out for screen readers — so this is the assertion
        // that can see the policy at all.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                selection = StatisticsSelection(metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)),
                series = MetricSeries(
                    key = MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
                    readings = listOf(
                        MetricReading(Instant.parse("2026-09-01T08:00:00Z"), 4_000_000.0),
                        MetricReading(Instant.parse("2026-09-15T08:00:00Z"), 4_500_000.0),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MIN).assertTextEquals("0 kg")
    }

    @Test
    fun aLevelMetric_namesItsAxisEndsInWords() {
        // N388: the scale read 0 and 3 under the unit "level" — the vocabulary N381 replaced rather than
        // kept. A recorded value is one of the four levels, so the ends say the words a lifter chose.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                selection = StatisticsSelection(metric = MetricKey.Workout(TrendMetric.MUSCLE_FEEL)),
                series = MetricSeries(
                    key = MetricKey.Workout(TrendMetric.MUSCLE_FEEL),
                    readings = listOf(
                        MetricReading(Instant.parse("2026-09-01T08:00:00Z"), Level.HIGH.rank.toDouble()),
                        MetricReading(Instant.parse("2026-09-15T08:00:00Z"), Level.VERY_HIGH.rank.toDouble()),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MIN).assertTextEquals("Low")
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MAX).assertTextEquals("Very high")
    }

    @Test
    fun theChartSaysWhenItStartsAndEnds_andOnWhatScale() {
        // A canvas cannot be read by a screen reader, and "when did this start and end" is the first question
        // even for a reader who can see the line (ROADMAP N37).
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_FIRST_DATE).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_LAST_DATE).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MIN).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MAX).assertExists()
        // N196: the scale is a gutter beside the figure, not a row underneath it.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_AXIS).assertExists()
        // N209: and the time axis names a point between its ends.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MIDDLE_DATE).assertExists()
    }

    @Test
    fun theSummaryNumbers_followTheFigure_ratherThanSittingAboveIt() {
        // N208: the three numbers summarise the window, and the window is what the figure is for.
        setScreen()

        val chart = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART)
            .getUnclippedBoundsInRoot().top
        val overview = composeTestRule.onNodeWithTag(TestTags.Statistics.OVERVIEW_SESSIONS)
            .getUnclippedBoundsInRoot().top

        assertThat(overview).isGreaterThan(chart)
    }

    @Test
    fun theScaleSitsBesideTheFigure_andCarriesItsMiddleToo() {
        // N196: three numbers against the figure's own top, middle and foot, so "min" and "max" say which end
        // of the line they belong to.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_AXIS)
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun theFigureTakesItsSizeFromTheWindow_andExpandIsStillBigger() {
        // B261: the inline figure was a fixed 180 dp regardless of the window, so the screen whose subject it is
        // drew a fifth of a phone. It takes a share of the window now, and the guarantee the two sizes keep is
        // that the expanded one is larger (B263): the floor is conditional, so the only height this test can
        // assert for the card is the ceiling - the unit test pins the arithmetic.
        setScreen()

        val inline = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART).getUnclippedBoundsInRoot()
        val inlineHeight = inline.bottom - inline.top
        assertWithMessage("the figure is sized from the window, and the ceiling still holds")
            .that(inlineHeight)
            .isAtMost(INLINE_CHART_MAX_HEIGHT)

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPAND).performScrollTo().performClick()

        val expanded = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPANDED_FIGURE)
            .getUnclippedBoundsInRoot()
        assertWithMessage("expanded is the bigger read")
            .that(expanded.bottom - expanded.top)
            .isGreaterThan(inlineHeight)
    }

    @Test
    fun theFigure_canBeOpenedAtFullHeight_andClosedAgain() {
        // N201: the card's height is the screen's choice; expanding is the reader overruling it for a moment
        // without leaving the range and metric they chose.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPAND).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPANDED).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPANDED_FIGURE).assertExists()
        // N206: the dialog is named, so a screen reader announces what it opened.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPANDED_TITLE).assertExists()
        // B213: and the window itself carries the name, rather than only the heading inside it.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPANDED)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
        // B219: the body scrolls, so a short window loses nothing but a swipe.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPANDED_BODY)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
        // N204: the expanded view carries the card's extras — its dates are on screen twice now.
        composeTestRule.onAllNodesWithTag(TestTags.Statistics.CHART_FIRST_DATE).assertCountEquals(2)

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_COLLAPSE).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_EXPANDED).assertDoesNotExist()
    }

    @Test
    fun touchingTheFigureReadsTheReadingUnderTheFinger() {
        // N200: a crosshair and a line of text, so a phone-sized figure can be interrogated without leaving it.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART).performTouchInput { down(centerLeft) }

        composeTestRule.onNodeWithTag(TestTags.Statistics.SCRUB_READOUT).assertExists()
        // N206: and it is announced, because a value only a sighted finger can have is half a feature.
        composeTestRule.onNodeWithTag(TestTags.Statistics.SCRUB_READOUT)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))

        // B216: and it goes when the finger does. A readout that outlived its touch would be a value nobody is
        // reading, drawn against a figure that is no longer being pointed at.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART).performTouchInput { up() }
        composeTestRule.onNodeWithTag(TestTags.Statistics.SCRUB_READOUT).assertDoesNotExist()
    }

    @Test
    fun pinchingTheFigure_reportsTheScaleAndItsFocus() {
        // N213: the figure reports a two-finger scale and where it is centred; the window it becomes is the
        // ViewModel's business (and is tested there).
        val zooms = mutableListOf<Pair<Float, Float>>()
        setScreen(onPinch = { scale, focus -> zooms += scale to focus })

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART).performTouchInput {
            down(0, center + Offset(-20f, 0f))
            advanceEventTime(16)
            down(1, center + Offset(20f, 0f))
            advanceEventTime(16)
            moveTo(0, center + Offset(-90f, 0f))
            advanceEventTime(16)
            moveTo(1, center + Offset(90f, 0f))
            advanceEventTime(16)
            up(0)
            up(1)
        }

        // Fingers moving apart is a zoom in, and they move symmetrically about the centre: every magnifying
        // event says a real scale and a focus at the middle, not merely some number in range (B237).
        val pinches = zooms.filter { (scale, _) -> scale > 1f }
        assertThat(pinches).isNotEmpty()
        // A real magnification happened, and once both fingers have moved the event is centred. The fingers
        // move one at a time, so the intermediate events are asymmetric on purpose.
        assertThat(pinches.any { (scale, _) -> scale > 1.5f }).isTrue()
        assertThat(pinches.any { (scale, focus) -> scale > 1f && focus in 0.45f..0.55f }).isTrue()
    }

    @Test
    fun aScreenReaderCanStepThroughTheReadings() {
        // B213: the readout is announced, but only a finger could move it. The figure carries the two steps, so
        // the reader N206 named can read every point on it without a touch.
        setScreen()

        val actions = composeTestRule.onNodeWithTag(TestTags.Statistics.CHART)
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
        assertThat(actions).hasSize(2)

        actions[1].action()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.Statistics.SCRUB_READOUT).assertExists()
    }

    @Test
    fun oneReading_isANumberRatherThanALine() {
        // The chart needs two points to mean anything; the axis labels would be describing a line that is not
        // drawn, so they go with it.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                series = MetricSeries(
                    key = MetricKey.Body(BodyMetric.WEIGHT),
                    readings = listOf(MetricReading(Instant.parse("2026-09-01T08:00:00Z"), 82_000.0)),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_FIRST_DATE).assertDoesNotExist()
    }

    @Test
    fun theReadingsAreCollapsed_untilTheyAreAskedFor() {
        // The chart is what the screen is for; a year of readings is a wall of numbers to anyone who has not
        // asked for one — but the summaries are not behind that fold any more (N221).
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.READINGS_TOGGLE).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.reading(0)).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Statistics.SUMMARY_AVERAGE).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.SUMMARY_TREND).assertExists()
    }

    @Test
    fun expanding_showsTheReadingsNewestFirst() {
        setScreen()

        // The screen scrolls and the chart's labels sit above this, so the control may be below the fold:
        // Compose dispatches a click at coordinates, and a node that is not on screen is not clickable.
        composeTestRule.onNodeWithTag(TestTags.Statistics.READINGS_TOGGLE).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.reading(0)).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.reading(1)).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.reading(2)).assertDoesNotExist()
    }

    @Test
    fun theReadingsHeader_statesWhetherItIsOpen() {
        // N221: the label carries the count and the icon carries the direction, and neither reaches a screen
        // reader — so the disclosure says which state it is in.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.READINGS_TOGGLE)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.StateDescription,
                    collapsedReadings,
                ),
            )
            .performScrollTo()
            .performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.READINGS_TOGGLE)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.StateDescription,
                    expandedReadings,
                ),
            )
    }

    @Test
    fun theSummary_comesBeforeTheTargetAndTheEvidence() {
        // N221's order: what the series says, then the target it is measured against, then the totals, then the
        // rows it is made of.
        setScreen()

        val average = composeTestRule.onNodeWithTag(TestTags.Statistics.SUMMARY_AVERAGE)
            .getUnclippedBoundsInRoot().top
        val trend = composeTestRule.onNodeWithTag(TestTags.Statistics.SUMMARY_TREND)
            .getUnclippedBoundsInRoot().top
        val targetRate = composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY)
            .getUnclippedBoundsInRoot().top
        val overview = composeTestRule.onNodeWithTag(TestTags.Statistics.OVERVIEW_SESSIONS)
            .getUnclippedBoundsInRoot().top
        val readings = composeTestRule.onNodeWithTag(TestTags.Statistics.READINGS_TOGGLE)
            .getUnclippedBoundsInRoot().top

        assertWithMessage("the average comes before the trend").that(average).isLessThan(trend)
        assertWithMessage("and the trend before the target").that(trend).isLessThan(targetRate)
        assertWithMessage("the target before the totals").that(targetRate).isLessThan(overview)
        assertWithMessage("and the evidence last").that(overview).isLessThan(readings)
    }

    @Test
    fun withNothingRecorded_thereIsNoReadingsControl() {
        // A disclosure control that opens onto emptiness is worse than no control.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                series = MetricSeries(
                    key = MetricKey.Body(BodyMetric.WEIGHT),
                    readings = listOf(MetricReading(Instant.parse("2026-09-01T08:00:00Z"), null)),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.READINGS_TOGGLE).assertDoesNotExist()
    }

    @Test
    fun measurementsAreReachable_fromHere() {
        // The regression this action fixes: deleting the trends screen took its measurements link with it,
        // and the screen was registered but reachable from nowhere.
        var opened = false
        setScreen(onOpenMeasurements = { opened = true })

        composeTestRule.onNodeWithTag(TestTags.Statistics.MEASUREMENTS).performClick()

        assertThat(opened).isTrue()
    }

    @Test
    fun withoutAWiredAction_thereIsNoMeasurementsButton() {
        // Like every other optional action here: a preview or a test that does not exercise it gets no dead
        // control.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.MEASUREMENTS).assertDoesNotExist()
    }

    @Test
    fun adherenceIsReachable_fromHere() {
        // The aggregate over the session-level plan-versus-actual (ROADMAP P3.5), pushed from the tab that
        // answers how everything is going rather than earning a sixth tab (N34).
        var opened = false
        setScreen(onOpenAdherence = { opened = true })

        composeTestRule.onNodeWithTag(TestTags.Statistics.ADHERENCE).performClick()

        assertThat(opened).isTrue()
    }

    @Test
    fun withoutAWiredAdherenceAction_thereIsNoButton() {
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.ADHERENCE).assertDoesNotExist()
    }

    @Test
    fun theLiftPicker_offersTheLibrary_andReportsTheChoice() {
        var chosen: String? = null
        setScreen(
            state = stateWithLifts(
                lifts = listOf(
                    lift("back-squat", "Back Squat"),
                    lift("bench-press", "Barbell Bench Press"),
                ),
                selection = StatisticsSelection(metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)),
            ),
            onSelectExercise = { chosen = it },
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()
        // Nothing is above the rest — no current lift and no history — so the library is the list rather
        // than a disclosure over it (N394).
        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("bench-press")).performClick()

        assertThat(chosen).isEqualTo("bench-press")
        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_PICKER).assertDoesNotExist()
    }

    @Test
    fun theLiftPicker_hasAName_andAClose() {
        // A dialog is a window a screen reader must be able to name, and the header says it for a sighted
        // reader too; the way out sits above the list rather than under it (N206).
        setScreen(
            state = stateWithLifts(
                lifts = listOf(lift("back-squat", "Back Squat")),
                selection = StatisticsSelection(metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_TITLE).assertTextEquals("Choose a lift")
        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_CLOSE).performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_PICKER).assertDoesNotExist()
    }

    @Test
    fun theLiftIndex_pinsTheCurrentLift_thenListsHistory_andDisclosesTheRest() {
        // N394: the index ranks what is about to be chosen. The lift on screen is first whatever its
        // history, the trained movements follow newest first, and the untrained rest is one tap away.
        val lifts = listOf(
            lift("back-squat", "Back Squat"),
            lift("bench-press", "Barbell Bench Press"),
            lift("deadlift", "Deadlift"),
        )
        setScreen(
            state = stateWithLifts(
                lifts = lifts,
                selection = StatisticsSelection(
                    metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
                    exerciseId = "bench-press",
                ),
                lastTrained = mapOf(
                    "deadlift" to Instant.parse("2026-09-01T10:00:00Z"),
                    "bench-press" to Instant.parse("2026-09-10T10:00:00Z"),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_PICKER).assertExists()
        composeTestRule.onNodeWithText("Current").assertExists()
        composeTestRule.onNodeWithText("Trained").assertExists()
        // The untrained lift is the only one left, so it waits behind the disclosure.
        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("back-squat")).assertDoesNotExist()

        val current = composeTestRule.onNodeWithTag(TestTags.Statistics.lift("bench-press"))
            .getUnclippedBoundsInRoot()
        val trained = composeTestRule.onNodeWithTag(TestTags.Statistics.lift("deadlift"))
            .getUnclippedBoundsInRoot()
        val disclosure = composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_ALL)
            .getUnclippedBoundsInRoot()
        assertTrue("the current lift is above the trained one", current.top < trained.top)
        assertTrue("and the rest is below both", trained.bottom < disclosure.top)

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_ALL).performClick()

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_LIST)
            .performScrollToNode(hasTestTag(TestTags.Statistics.lift("back-squat")))
        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("back-squat")).assertExists()
    }

    @Test
    fun theLiftPicker_searchReachesTheWholeLibrary_andSaysWhenNothingMatches() {
        // A query is not scoped to what the dialog is showing (N394): the collapsed rest is searchable too,
        // and an answer of nothing is a sentence rather than a blank list.
        setScreen(
            state = stateWithLifts(
                lifts = listOf(
                    lift("back-squat", "Back Squat"),
                    lift("bench-press", "Barbell Bench Press"),
                ),
                selection = StatisticsSelection(
                    metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
                    exerciseId = "bench-press",
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_SEARCH).performTextInput("squat")

        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("back-squat")).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("bench-press")).assertDoesNotExist()

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_SEARCH).performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_SEARCH).performTextInput("zzz")

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_NO_MATCHES).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("back-squat")).assertDoesNotExist()
    }

    @Test
    fun aSearchHit_saysWhichFamilyItCameFrom() {
        // The query matches the category as well as the name, so a hit has to say why it is there — the
        // rule the metric menu set for its groups (N198, B210), applied to a family (N394).
        val category = lift("cat-bench", "Bench Press", rowKind = RowKind.CATEGORY)
        val movement = lift("close-grip-press", "Close Grip Press", parentId = category.id)
        setScreen(
            state = stateWithLifts(
                lifts = listOf(movement),
                library = listOf(category, movement),
                selection = StatisticsSelection(metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()
        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT_SEARCH).performTextInput("bench")

        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("close-grip-press")).assertExists()
        composeTestRule.onNodeWithText("Bench Press").assertExists()
    }

    @Test
    fun aFamilyHead_isChosenFromTheIndex_whereTheMetricReadsOne() {
        // ROADMAP N97, B98: a category is still selectable where the metric reads a family, and the row says
        // what choosing it draws (N394 keeps the label the menu had).
        val category = lift("cat-bench", "Bench Press", rowKind = RowKind.CATEGORY)
        val movement = lift("barbell-bench-press", "Barbell Bench Press", parentId = category.id)
        var chosen: String? = null
        setScreen(
            state = stateWithLifts(
                lifts = listOf(category, movement),
                selection = StatisticsSelection(metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)),
                acceptsHead = true,
            ),
            onSelectExercise = { chosen = it },
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()
        composeTestRule.onNodeWithText("All in this family").assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.lift("cat-bench")).performClick()

        assertThat(chosen).isEqualTo("cat-bench")
    }

    @Test
    fun aCategory_readsAsAFamily_whereTheMetricTakesOne() {
        // ROADMAP N97, B98, N110: a **category** heads a family — the movements filed under it — so it reads
        // as the whole family under a metric that takes a head, and the picker says so before it is chosen.
        val category = lift("cat-bench", "Bench Press", rowKind = RowKind.CATEGORY)
        val movement = lift("barbell-bench-press", "Barbell Bench Press", parentId = category.id)
        setScreen(
            state = stateWithLifts(
                lifts = listOf(category, movement),
                selection = StatisticsSelection(
                    metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
                    exerciseId = category.id,
                ),
                acceptsHead = true,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT)
            .assertTextContains("Bench Press · all exercises")

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()
        composeTestRule.onNodeWithText("All in this family").assertExists()
    }

    @Test
    fun aMovement_readsAsOneLift_whereTheMetricDoesNot() {
        // The other half of B98: a movement is always the one lift it is (N110), so under a metric that reads
        // a single id the label promises exactly that — "all exercises" would promise a family it never draws.
        val category = lift("cat-bench", "Bench Press", rowKind = RowKind.CATEGORY)
        val movement = lift("barbell-bench-press", "Barbell Bench Press", parentId = category.id)
        setScreen(
            state = stateWithLifts(
                lifts = listOf(movement),
                library = listOf(category, movement),
                selection = StatisticsSelection(
                    metric = MetricKey.Exercise(ExerciseTrendMetric.HEAVIEST_SET),
                    exerciseId = movement.id,
                ),
                acceptsHead = false,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).assertTextEquals("Barbell Bench Press")

        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).performClick()
        composeTestRule.onNodeWithText("All in this family").assertDoesNotExist()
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

    /**
     * The state with the picker's index derived, as the ViewModel derives it (N394).
     *
     * The screen reads the index rather than sorting the library itself, so a test that gives it a library
     * gives it the order too — the same dependency the real state has.
     */
    private fun stateWithLifts(
        lifts: List<Exercise>,
        selection: StatisticsSelection,
        library: List<Exercise> = lifts,
        acceptsHead: Boolean = false,
        lastTrained: Map<String, Instant> = emptyMap(),
    ) = StatisticsUiState(
        isLoading = false,
        selection = selection,
        lifts = lifts,
        liftIndex = liftIndex(
            lifts = lifts,
            library = library,
            lastTrained = lastTrained,
            selectedId = selection.exerciseId.takeIf {
                MetricRegistry.entryFor(selection.metric).needsExercise
            },
        ),
        acceptsHead = acceptsHead,
        series = series,
    )

    @Test
    fun aMetricThatNeedsALift_asksForOne() {
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                selection = StatisticsSelection(metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME)),
                series = series,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHOOSE_LIFT).assertExists()
    }

    @Test
    fun aMetricThatNeedsNothing_doesNotAsk() {
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.CHOOSE_LIFT).assertDoesNotExist()
    }

    @Test
    fun withALiftAlreadyChosen_thePickerIsStillOffered() {
        // The defect this guards: the picker was drawn only while *nothing* was selected, and every entry
        // point selects a lift, so arriving from the library or from a lift just performed left no way to
        // change it. The prompt is for the empty case; the control is for either.
        setScreen(
            state = stateWithLifts(
                lifts = listOf(lift("back-squat", "Back Squat"), lift("bench-press", "Barbell Bench Press")),
                selection = StatisticsSelection(
                    metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
                    exerciseId = "back-squat",
                ),
            ),
        )

        // No question, because an answer is already on screen...
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHOOSE_LIFT).assertDoesNotExist()
        // ...but the control that changes the answer is.
        composeTestRule.onNodeWithTag(TestTags.Statistics.LIFT).assertExists()
    }

    @Test
    fun theChosenLift_isTheOneTheControlNames() {
        setScreen(
            state = stateWithLifts(
                lifts = listOf(lift("back-squat", "Back Squat"), lift("bench-press", "Barbell Bench Press")),
                selection = StatisticsSelection(
                    metric = MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
                    exerciseId = "bench-press",
                ),
            ),
        )

        composeTestRule.onNodeWithText("Barbell Bench Press").assertExists()
    }

    @Test
    fun aLoadingMessage_isCentredInTheBody() {
        // B384: the message is outside the vertical scroll now, so it gets the Scaffold body's bounded height.
        setScreen(state = StatisticsUiState(isLoading = true))

        val message = composeTestRule.onNodeWithText("Loading statistics…").getUnclippedBoundsInRoot()
        val root = composeTestRule.onRoot().getUnclippedBoundsInRoot()
        val messageCentre = (message.top + message.bottom) / 2
        val rootCentre = (root.top + root.bottom) / 2

        assertTrue((messageCentre - rootCentre).value < 80f)
    }

    @Test
    fun loading_saysSo_ratherThanClaimingZero() {
        // The overview reads "0 workouts · 0 kg" from the default state, which is a claim about data that has
        // not been read yet — and the same zeros used to appear behind a failed read.
        setScreen(state = StatisticsUiState(isLoading = true))

        composeTestRule.onNodeWithText("Loading statistics…").assertExists()
    }

    @Test
    fun aFailedRead_saysSo_ratherThanClaimingZero() {
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                error = DataError.Storage(IOException("disk full")),
            ),
        )

        composeTestRule.onNodeWithText("Couldn’t save that. Your last change may not be stored.").assertExists()
    }

    @Test
    fun withNoGoal_theWeightSectionSaysSo_andSaysNothingElse() {
        // N135: the rate is derived from the goal, so a lifter with no goal has nothing to be short of — and
        // the row that sets the goal is the one above this.
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET).assertTextEquals("Set a goal")
        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_STATEMENT).assertDoesNotExist()
    }

    @Test
    fun theNoGoalWeightSection_opensTheGoalEditor() {
        // B486: "Set a goal" was a plain value, so the one screen that showed it offered no way to act.
        var opened = false
        setScreen(onOpenMeasurements = { opened = true })

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET)
            .assertHasClickAction()
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        assertTrue("the target row opens the goal editor's screen", opened)
    }

    @Test
    fun theDerivedRate_isShown_andThereIsNoFieldToTypeItIn() {
        // The pair that could disagree is gone: the goal sets the rate and this row reads it, so the field the
        // rate used to be typed into does not exist any more.
        setScreen(state = stateWithGoal(WeightGoal.Direction(gain = false)).copy(rateTarget = -262.5))

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET)
            .assertTextEquals("−0.262 kg per week")
    }

    @Test
    fun aPoundSetting_reachesTheWeightAverageAndTheVolumeOverview() {
        // B500: the app unit reaches body series and the overview, and the displays name the unit. The old
        // behaviour showed a pound lift's volume beside a kilogram body weight that was labelled nothing.
        val context = ApplicationProvider.getApplicationContext<Context>()
        setScreen(weightUnit = WeightUnit.POUNDS)
        val average = "${Weight.format(82_500L, WeightUnit.POUNDS)} " +
            context.getString(R.string.unit_pounds)
        val volume = "${Weight.format(96_000_000L, WeightUnit.POUNDS)} " +
            context.getString(R.string.unit_pounds)

        // The axis middle can carry the same number as the average, so reach the summary row by its tag.
        composeTestRule.onNodeWithTag(TestTags.Statistics.SUMMARY_AVERAGE)
            .onChildren()
            .filter(hasText(average))
            .assertCountEquals(1)
        composeTestRule.onNodeWithTag(TestTags.Statistics.OVERVIEW_VOLUME).assertTextEquals(volume)
        // B500: the scale beside the figure names the same unit as the average and the readings.
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MIN)
            .assertTextContains(context.getString(R.string.unit_pounds), substring = true)
        composeTestRule.onNodeWithTag(TestTags.Statistics.CHART_MAX)
            .assertTextContains(context.getString(R.string.unit_pounds), substring = true)
    }

    @Test
    fun theWeightTargetRate_followsTheAppUnit() {
        // B500: the rate beside the chart is a weight per week too; it read "kg per week" in lb mode.
        val context = ApplicationProvider.getApplicationContext<Context>()
        setScreen(
            state = stateWithGoal(WeightGoal.Target(75_000L)).copy(rateTarget = -1_000.0),
            weightUnit = WeightUnit.POUNDS,
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET).assertTextEquals(
            "−${Weight.format(1_000L, WeightUnit.POUNDS)} ${context.getString(R.string.unit_pounds)} per week",
        )
    }

    @Test
    fun aTargetWeight_saysAroundWhen() {
        // N151: the date is the rate's implication, not a deadline the rate was derived from.
        setScreen(
            state = stateWithGoal(WeightGoal.Target(75_000L)).copy(
                rateTarget = -520.0,
                rateBand = (-640.0)..(-400.0),
                targetDate = LocalDate.of(2026, 12, 25),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET_DATE)
            .assertTextEquals("Around Dec 25, 2026")
    }

    @Test
    fun aReachedTarget_saysSo_ratherThanDatingIt() {
        setScreen(
            state = stateWithGoal(WeightGoal.Target(80_500L)).copy(
                targetReached = true,
                // The production state used to carry these beside "reached"; the section must not draw them.
                rateTarget = -520.0,
                rateBand = (-640.0)..(-400.0),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET)
            .assertTextEquals("Target reached")
        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET_DATE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_BAND).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_STATEMENT).assertDoesNotExist()
    }

    @Test
    fun theEnergyStatement_readsTheWholeSeries_ratherThanTheChartWindow() {
        // The chart can be showing seven days while the whole series has the eight readings over 21 days N98
        // requires. The verdict must speak, or the default range silences it by construction (B141).
        val whole = (0L..7L).map { week ->
            MetricReading(
                Instant.parse("2026-09-01T08:00:00Z").plus(Duration.ofDays(week * 7)),
                80_000.0 - 520.0 * week,
            )
        }
        setScreen(
            state = stateWithGoal(WeightGoal.Direction(gain = false)).copy(
                goalReadings = whole,
                rateTarget = -520.0,
                rateBand = (-640.0)..(-400.0),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_STATEMENT)
            .assertTextEquals("Your trend is where you asked it to be")
    }

    @Test
    fun theDerivedRate_isShown_withTheBandItIsJudgedAgainst() {
        // N149: the target is the number the adjustment works from; the band is what says whether the trend
        // is on it, and a loss reads as one negative interval rather than a magnitude to re-sign.
        setScreen(
            state = stateWithGoal(WeightGoal.Direction(gain = false)).copy(
                rateTarget = -520.0,
                rateBand = (-640.0)..(-400.0),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET)
            .assertTextEquals("−0.52 kg per week")
        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_BAND)
            .assertTextEquals("On target between −0.64 and −0.4 kg per week")
    }

    @Test
    fun withAGoal_andTooFewWeighIns_itSaysSoRatherThanGuessing() {
        // The floor N98 sets: two weigh-ins are a number and not a trend, so there is no kcal figure to draw —
        // and the section says that rather than leaving a gap where a number would be.
        setScreen(
            state = stateWithGoal(WeightGoal.Direction(gain = false)).copy(rateTarget = -700.0),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_STATEMENT)
            .assertTextEquals("Not enough weigh-ins yet")
    }

    @Test
    fun aLiftSeries_hasNoEnergySectionAtAll() {
        // The rate is the weight metric's: a lift's trend is not something anybody eats against.
        setScreen(
            state = stateWithGoal(WeightGoal.Target(80_000L)).copy(
                series = MetricSeries(
                    key = MetricKey.Exercise(ExerciseTrendMetric.ESTIMATED_1RM),
                    readings = listOf(
                        MetricReading(Instant.parse("2026-09-01T08:00:00Z"), 100_000.0),
                        MetricReading(Instant.parse("2026-09-15T08:00:00Z"), 105_000.0),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY).assertDoesNotExist()
    }

    @Test
    fun aPlansTarget_isDrawn_andNamedUnderTheChart() {
        // N39: what the plan prescribes beside what the lifter did — a prescription, and named so it is not
        // read as the goal the lifter typed.
        setScreen(
            state = StatisticsUiState(
                isLoading = false,
                range = StatisticsRange(RangeKind.LAST_MONTH),
                series = MetricSeries(
                    key = MetricKey.Exercise(ExerciseTrendMetric.HEAVIEST_SET),
                    readings = listOf(
                        MetricReading(Instant.parse("2026-09-01T08:00:00Z"), 90_000.0),
                        MetricReading(Instant.parse("2026-09-15T08:00:00Z"), 95_000.0),
                    ),
                ),
                planTargets = listOf(
                    PlanTarget(
                        templateId = "t1",
                        templateName = "Push day",
                        weightGrams = 100_000L,
                        reps = 5,
                        assistanceGrams = null,
                        rpeHalves = null,
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Plans: Push day 100 kg").assertExists()
    }

    @Test
    fun withNoPlanPrescribingTheLift_thereIsNoLineUnderTheChart() {
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.Statistics.PLAN_TARGETS).assertDoesNotExist()
    }

    @Test
    fun aMaintenanceGoal_readsAsACorridor_ratherThanARateOfZero() {
        // N135: "hold within ±X" is what makes maintenance a goal; a literal 0.0 kg/week is broken by the
        // first glass of water, so neither the goal row nor the rate row draws one.
        setScreen(state = stateWithGoal(WeightGoal.Maintain(80_000L)))

        // The goal's own row is on the measurements screen now; what stays here is the rate it derives, drawn
        // as the corridor rather than as a zero.
        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_TARGET).assertTextEquals("80 ±1 kg")
    }

    @Test
    fun aMaintenanceGapBeyondTheCap_saysMoreThan_ratherThanAWeekNumber() {
        // B482: the section and the weigh-in prompt share one wording; this is the statistics half.
        val heavy = (0L..7L).map { week ->
            MetricReading(Instant.parse("2026-01-01T08:00:00Z").plus(Duration.ofDays(week * 7)), 120_000.0)
        }
        setScreen(
            state = stateWithGoal(WeightGoal.Maintain(80_000L)).copy(goalReadings = heavy),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_STATEMENT).assertTextEquals(
            "More than 1500 kcal a day less than you are eating now",
        )
    }

    @Test
    fun aWeightHeldSinceTheGoal_isNotJudgedAgainstTheBodyBeforeIt() {
        // The report: a lifter bulked from 65 kg, now holds 89-91 under a maintain goal of 90 ±1, and the
        // whole-history fit made the section say "more than 1500 kcal more". The goal's own period is what the
        // verdict reads, so the bodyweight from before it cannot speak.
        val old = (0L until 35L).map { week ->
            MetricReading(Instant.parse("2025-01-01T08:00:00Z").plus(Duration.ofDays(week * 7)), 65_000.0)
        }
        val goalStart = Instant.parse("2025-10-10T08:00:00Z")
        val sinceGoal = (0L until 22L).map { day ->
            MetricReading(goalStart.plus(Duration.ofDays(day)), 89_000.0 + 2_000.0 * day / 21)
        }
        setScreen(
            state = stateWithGoal(WeightGoal.Maintain(90_000L)).copy(
                goalReadings = old + sinceGoal,
                weightGoalStart = goalStart,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_STATEMENT)
            .assertTextEquals("Your trend is where you asked it to be")
    }

    @Test
    fun aMaintenanceGoal_belowTheFloor_saysWaiting_ratherThanQuotingANumber() {
        // B480: the default two weigh-ins are below N98's floor; the corridor branch used to quote a figure
        // from them while the rate branch and the weigh-in prompt both refused.
        setScreen(state = stateWithGoal(WeightGoal.Maintain(80_000L)))

        composeTestRule.onNodeWithTag(TestTags.Statistics.ENERGY_STATEMENT)
            .assertTextEquals("Not enough weigh-ins yet")
    }

    private fun stateWithGoal(
        goal: WeightGoal?,
        periods: List<GoalPeriod> = emptyList(),
    ) = StatisticsUiState(
        isLoading = false,
        range = StatisticsRange(RangeKind.LAST_MONTH),
        series = weightSeries(),
        weightGoal = goal,
        goalPeriods = periods,
        // The history judges each period against the readings in it (B141), which in a hand-built state is
        // the series the chart draws.
        goalReadings = weightSeries().readings,
    )
}

/** A pair of weigh-ins: enough for a chart, which is where the target line lives. */
private fun weightSeries() = MetricSeries(
    key = MetricKey.Body(BodyMetric.WEIGHT),
    readings = listOf(
        MetricReading(Instant.parse("2026-09-01T08:00:00Z"), 83_000.0),
        MetricReading(Instant.parse("2026-09-15T08:00:00Z"), 82_000.0),
    ),
)

/**
 * A body series that is **not** weight, for the tests of the plain level target (N135).
 *
 * The weight metric states a *kind* as well, so it has its own row; every other metric still sets one number.
 */
private fun fatSeries() = MetricSeries(
    key = MetricKey.Body(BodyMetric.BODY_FAT),
    readings = listOf(
        MetricReading(Instant.parse("2026-09-01T08:00:00Z"), 1_830.0),
        MetricReading(Instant.parse("2026-09-15T08:00:00Z"), 1_800.0),
    ),
)
