package com.example.androidapp.ui.history

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.R
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.model.Activity
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.SoreMuscle
import com.example.androidapp.domain.model.WorkoutProgram
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.components.WriteOutcome
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Instrumented UI tests for the history detail screen (ROADMAP P1.6, P1.7).
 *
 * The stateless composable, so no Hilt container and no repository: the state is
 * handed in and the callbacks are recorded. This covers the wiring the data-layer
 * tests cannot — that the editor actually opens and that deleting asks first.
 */
@RunWith(AndroidJUnit4::class)
class WorkoutDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val state = WorkoutDetailUiState(
        isLoading = false,
        session = WorkoutSession(
            id = "a",
            startedAt = Instant.parse("2026-09-28T07:00:00Z"),
            finishedAt = Instant.parse("2026-09-28T08:00:00Z"),
        ),
        exercises = listOf(
            HistoryExercise(
                id = "se1",
                exerciseId = "back-squat",
                name = "Back Squat",
                sets = listOf(HistorySet(id = "set1", reps = 5, weightGrams = 100_000)),
            ),
        ),
    )

    @Test
    fun aStepOfferedAndNotTaken_isStatedOnThePastWorkout() {
        // ROADMAP N236: the sentence the review uses, on the screen the same session is read from later.
        setScreen(
            state.copy(
                exercises = listOf(state.exercises.single().copy(declinedDirections = setOf(ProgressionDirection.REPS)))
            )
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_STEP_DECLINED).assertExists()
        composeTestRule.onNodeWithText("Step offered, not taken: reps", substring = true).assertExists()
    }

    @Test
    fun aSessionThatDeclinedNothing_saysNothingAboutAStep() {
        setScreen(state)

        composeTestRule.onNodeWithTag(TestTags.HISTORY_STEP_DECLINED).assertDoesNotExist()
    }

    @Test
    fun aFailedAttemptAboveABestSingle_readsAsAOneRepMaxTest() {
        // N329/N330: the history keeps the failed attempt and reads the test as its own card, without
        // letting the attempt become the session's heaviest set or 1RM.
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "set1", reps = 1, weightGrams = 137_500L),
                            HistorySet(
                                id = "set2",
                                reps = 0,
                                weightGrams = 140_000L,
                                setType = SetType.FAILED_ATTEMPT,
                            ),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_ONE_REP_MAX_TEST).assertExists()
        composeTestRule.onNodeWithText("1RM test").assertExists()
        composeTestRule.onNodeWithText("Best single 137.5 kg").assertExists()
        composeTestRule.onNodeWithText("Attempted 140 kg — failed").assertExists()
    }

    @Test
    fun aTestWithWarmUpsAndSeveralAttempts_readsAsOneStory() {
        // N330: every failed attempt above the best, not only the heaviest, and the warm-ups that led in.
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "w1", reps = 5, weightGrams = 60_000L, setType = SetType.WARMUP),
                            HistorySet(id = "w2", reps = 3, weightGrams = 100_000L, setType = SetType.WARMUP),
                            HistorySet(id = "set1", reps = 1, weightGrams = 137_500L),
                            HistorySet(
                                id = "set2",
                                reps = 0,
                                weightGrams = 140_000L,
                                setType = SetType.FAILED_ATTEMPT,
                            ),
                            HistorySet(
                                id = "set3",
                                reps = 0,
                                weightGrams = 142_500L,
                                setType = SetType.FAILED_ATTEMPT,
                            ),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithText("2 warm-ups").assertExists()
        composeTestRule.onNodeWithText("Best single 137.5 kg").assertExists()
        composeTestRule.onNodeWithText("Attempted 140 kg — failed").assertExists()
        composeTestRule.onNodeWithText("Attempted 142.5 kg — failed").assertExists()
    }

    @Test
    fun aFailedAttemptBelowTheBestSingle_isNotATest() {
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "set1", reps = 1, weightGrams = 137_500L),
                            HistorySet(
                                id = "set2",
                                reps = 0,
                                weightGrams = 130_000L,
                                setType = SetType.FAILED_ATTEMPT,
                            ),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_ONE_REP_MAX_TEST).assertDoesNotExist()
    }

    @Test
    fun aSuccessfulTestWithWarmUps_readsAsATest() {
        // N330: a test that never failed above its best is still a test. It is read when every working set
        // is a single and warm-ups led in; the result is the best single.
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "w1", reps = 5, weightGrams = 60_000L, setType = SetType.WARMUP),
                            HistorySet(id = "w2", reps = 3, weightGrams = 100_000L, setType = SetType.WARMUP),
                            HistorySet(id = "s1", reps = 1, weightGrams = 135_000L),
                            HistorySet(id = "s2", reps = 1, weightGrams = 140_000L),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_ONE_REP_MAX_TEST).assertExists()
        composeTestRule.onNodeWithText("Best single 140 kg").assertExists()
        composeTestRule.onNodeWithText("Attempted", substring = true).assertDoesNotExist()
    }

    @Test
    fun aSuccessfulTestWithoutWarmUps_readsAsATest() {
        // Two made singles are the evidence; warm-ups are context, not a requirement.
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "s1", reps = 1, weightGrams = 135_000L),
                            HistorySet(id = "s2", reps = 1, weightGrams = 140_000L),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_ONE_REP_MAX_TEST).assertExists()
        composeTestRule.onNodeWithText("Best single 140 kg").assertExists()
    }

    @Test
    fun aSingleTopSetWithWarmUps_isNotATest() {
        // One single is a heavy single; without a failed attempt or a second attempt there is no test to read.
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "w1", reps = 5, weightGrams = 60_000L, setType = SetType.WARMUP),
                            HistorySet(id = "s1", reps = 1, weightGrams = 140_000L),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_ONE_REP_MAX_TEST).assertDoesNotExist()
    }

    @Test
    fun aHeavySingleAmongWorkingSets_isNotATest() {
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "w1", reps = 5, weightGrams = 60_000L, setType = SetType.WARMUP),
                            HistorySet(id = "s1", reps = 1, weightGrams = 140_000L),
                            HistorySet(id = "s2", reps = 5, weightGrams = 100_000L),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_ONE_REP_MAX_TEST).assertDoesNotExist()
    }

    @Test
    fun aHold_readsAsItsDuration_andIsSpokenInWords() {
        // B256: the row is the one place a lifter reads a set back, and nothing tested that a hold renders
        // as "0:45" rather than "0 reps" — nor that a screen reader gets words instead of digits.
        setScreen(
            state.copy(
                exercises = listOf(
                    state.exercises.single().copy(
                        sets = listOf(
                            HistorySet(id = "set1", reps = 0, weightGrams = 0L, durationSeconds = 45),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithText("0:45", substring = true).assertExists()
        composeTestRule.onNodeWithContentDescription("45 seconds", substring = true).assertExists()
    }

    @Test
    fun anActivity_isNamed_andHasNoSetOrVolumeTotals() {
        // B167: an activity opened from history was an empty workout with "0 sets"; the title and the
        // totals now say what it was.
        setScreen(
            state.copy(
                session = state.session?.copy(activity = Activity.SWIMMING),
                exercises = emptyList(),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_TITLE).assertTextContains("Swimming")
        composeTestRule.onNodeWithText("0 sets").assertDoesNotExist()
    }

    @Test
    fun aSetRowSaysWhatTappingItDoes() {
        // P1.17: the row is editable, and a screen-reader user should be told that
        // rather than left to guess. The tag is what makes this assertable without
        // matching on a translated string. Since N84 the row is editable only in the editing mode, so the
        // label is asserted there — and its absence while reading is the other half, below.
        setScreen()
        editWorkout()

        // useUnmergedTree: a tag on a child of a merging parent is not visible in
        // the merged tree — the same trap the FAB hit earlier in this file.
        composeTestRule.onNodeWithTag(TestTags.SET_ROW, useUnmergedTree = true)
            .assert(hasClickLabel())
    }

    /**
     * Opens the past workout's ⋮, which is where every write lives since N84.
     *
     * The entries moved off the header and into the menu, so reaching one is two gestures now: this is the
     * first.
     */
    private fun openMenu() {
        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_MENU).performClick()
    }

    /** Chooses *Edit workout*: the mode that puts the rows' write affordances back (N84). */
    private fun editWorkout() {
        openMenu()
        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_EDIT).performClick()
    }

    /**
     * The set delete's label, read from the resources rather than spelled in English (B77).
     *
     * The rule is to address a control by its tag; where one has no tag, the resource is the next best
     * thing — a translated string is not a test's to hardcode. A tag of its own would put another per-id
     * helper in `TestTags` for one assertion, which is a cost rather than an assumption.
     */
    private fun setDeleteLabel(): String =
        ApplicationProvider.getApplicationContext<Context>().getString(R.string.set_delete)

    @Test
    fun whileReading_aPastWorkout_offersNoWayToWrite() {
        // N84: everything that writes is behind the menu, so a row that cannot be edited must not announce
        // an edit either — the rule a done exercise's sets already follow (N7).
        setScreen()

        composeTestRule.onNodeWithTag(TestTags.SET_ROW, useUnmergedTree = true)
            .assertHasNoClickAction()
        // And nothing recorded is not advertised at all (N101): this fixture's exercise carries no rating, so
        // there is no row here to read *or* to write — the absence is the whole of it.
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_RATING_ROW, useUnmergedTree = true)
            .assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(setDeleteLabel()).assertDoesNotExist()
    }

    @Test
    fun aRecordedRating_isReadableWhileReading_andStillNotWritable() {
        // The other half of N101, and N84's own rule: a rating that *exists* is still shown before *Edit
        // workout* is chosen, and it keeps N67's — a control that cannot write is not offered as one.
        setScreen(
            uiState = state.copy(
                exercises = listOf(
                    HistoryExercise(
                        id = "se1",
                        exerciseId = "back-squat",
                        name = "Back Squat",
                        sets = emptyList(),
                        muscleFeel = Level.VERY_HIGH,
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_RATING_ROW, useUnmergedTree = true)
            .assertIsDisplayed()
            .assertHasNoClickAction()
    }

    @Test
    fun editingTheWorkout_givesTheRowsTheirWritesBack() {
        // The other half of the mode: the same row, once *Edit workout* has been chosen.
        setScreen()
        editWorkout()

        composeTestRule.onNodeWithTag(TestTags.SET_ROW, useUnmergedTree = true)
            .assertHasClickAction()
        composeTestRule.onNodeWithContentDescription(setDeleteLabel()).assertExists()
    }

    @Test
    fun theEditEntry_statesWhichModeItIsIn() {
        // N7/N69's shape, applied to a mode: the entry that opens editing is the one that closes it, so its
        // label has to say which way it goes.
        setScreen()

        openMenu()
        composeTestRule.onNodeWithText("Edit workout").assertExists()
        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_EDIT).performClick()
        openMenu()

        composeTestRule.onNodeWithText("Done editing").assertExists()
    }

    @Test
    fun theTitle_namesThePlan_withTheDateUnderIt() {
        // N84, and N58's rule that the name is read live: the title is what the workout *was*, and the date
        // stays visible under it rather than being replaced by the name — so the two are asserted in the
        // order they are read, by position.
        setScreen(uiState = state.copy(templateName = "Push day"))

        val name = composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_TITLE).getUnclippedBoundsInRoot()
        val date = composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_DATE).getUnclippedBoundsInRoot()

        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_TITLE).assertTextContains("Push day")
        assertTrue("the date is not drawn under the name", date.top >= name.bottom)
    }

    @Test
    fun aWorkoutWithNoPlan_keepsItsOwnDateAsTheTitle() {
        // A session that began from nothing has no plan to name, so the date stays the title it always was
        // and there is no second line to draw.
        setScreen(uiState = state.copy(templateName = null))

        // The year, rather than the whole formatted date: the format is [HistoryFormat]'s own subject and
        // is asserted there, while what this test is about is *which* of the two strings is the title.
        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_TITLE)
            .assertTextContains("2026", substring = true)
        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_DATE).assertDoesNotExist()
    }

    @Test
    fun withNoExercises_theSaveActionIsNotOffered() {
        // ROADMAP N31: a workout with nothing to copy offers nothing. The repository refuses it too;
        // this is the half a user can see.
        setScreen(uiState = state.copy(exercises = emptyList()))
        openMenu()

        composeTestRule.onNodeWithTag(TestTags.DETAIL_SAVE_AS_PLAN).assertDoesNotExist()
    }

    @Test
    fun withExercises_itAsksForAName_beforeCopying() {
        var saved: String? = null
        setScreen(onSaveAsTemplate = { saved = it })
        openMenu()
        composeTestRule.onNodeWithTag(TestTags.DETAIL_SAVE_AS_PLAN).performClick()

        // A blank name is refused before the tap as well as by the repository.
        composeTestRule.onNodeWithTag(TestTags.DETAIL_PLAN_CONFIRM).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(TestTags.DETAIL_PLAN_NAME).performTextInput("Push day")
        composeTestRule.onNodeWithTag(TestTags.DETAIL_PLAN_CONFIRM).assertIsEnabled().performClick()

        assertEquals("Push day", saved)
    }

    @Test
    fun onceSaved_itOffersToOpenThePlan() {
        var opened: String? = null
        setScreen(savedTemplate = "t1", onOpenTemplate = { opened = it })

        composeTestRule.onNodeWithTag(TestTags.DETAIL_OPEN_NEW_PLAN).performClick()

        assertEquals("t1", opened)
    }

    @Test
    fun aSavedPlan_canBeScheduledIntoAProgram_onAChosenDay() {
        // P3.18: the copy's next question is when it is trained. The day is optional, and the slot it
        // writes is the program's, which is why this lands in that program's editor afterwards.
        var scheduled: Pair<String, DayOfWeek?>? = null
        setScreen(
            savedTemplate = "t1",
            programs = listOf(WorkoutProgram(id = "p1", name = "Upper/lower")),
            onScheduleTemplate = { programId, weekday -> scheduled = programId to weekday },
        )

        composeTestRule.onNodeWithTag(TestTags.DETAIL_SCHEDULE).performClick()
        composeTestRule.onNodeWithTag(TestTags.detailScheduleDay("WEDNESDAY")).performClick()
        composeTestRule.onNodeWithTag(TestTags.DETAIL_SCHEDULE_CONFIRM).performClick()

        assertThat(scheduled).isEqualTo("p1" to DayOfWeek.WEDNESDAY)
    }

    @Test
    fun withNoPrograms_theSavedPlan_offersOnlyItsEditor() {
        // Nothing to schedule into yet, so the offer does not stand there doing nothing.
        setScreen(savedTemplate = "t1")

        composeTestRule.onNodeWithTag(TestTags.DETAIL_SCHEDULE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.DETAIL_OPEN_NEW_PLAN).assertIsDisplayed()
    }

    @Test
    fun theMenuCorrectsTheDay_andItsAnswerReachesTheCallback() {
        // N266: a workout logged after the fact lands on the day the app was opened, and the one ⋮ is where the
        // day is corrected. The calendar opens on the day the session has, so confirming returns that day.
        var moved: LocalDate? = null
        setScreen(onMoveToDay = { moved = it })

        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_MENU).performClick()
        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_CHANGE_DAY).performClick()
        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_CHANGE_DAY_CONFIRM).performClick()

        assertThat(moved)
            .isEqualTo(Instant.parse("2026-09-28T07:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate())
    }

    @Test
    fun aCorrectedDay_isSaid_ratherThanLeftToTheHeader() {
        // N267: the write's whole effect is one header line, so the screen states the day it moved to — which is
        // also the only thing a screen reader can announce.
        val day = LocalDate.of(2026, 9, 26)
        setScreen(movedDay = day)

        val expected = ApplicationProvider.getApplicationContext<Context>().getString(
            R.string.history_detail_moved_to,
            HistoryFormat.date(
                day.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                zone = ZoneId.systemDefault(),
            ),
        )
        composeTestRule.onNodeWithText(expected).assertExists()
    }

    @Test
    fun thePreviousTraining_isDated_andEachSetSaysWhatMoved() {
        // N306: the date is stated once per exercise, and the set says only its own change.
        setScreen(
            uiState = state.copy(
                exercises = state.exercises.map {
                    it.copy(
                        sets = listOf(HistorySet(id = "set1", reps = 6, weightGrams = 102_500L)),
                        previous = HistoryPrevious(
                            sets = listOf(PastSet(reps = 5, weightGrams = 100_000L)),
                            startedAt = Instant.parse("2026-09-20T07:00:00Z"),
                        ),
                    )
                },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_VS_LAST_TIME).assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.HISTORY_VS_LAST_TIME)
            .assertTextContains("vs last time", substring = true)
        composeTestRule.onNodeWithTag(TestTags.HISTORY_SET_DELTA).assertTextContains("+2.5 kg · +1 rep")
    }

    @Test
    fun anUnchangedSet_saysSameAsLastTime_ratherThanZeroes() {
        setScreen(
            uiState = state.copy(
                exercises = state.exercises.map {
                    it.copy(
                        previous = HistoryPrevious(
                            sets = listOf(PastSet(reps = 5, weightGrams = 100_000L)),
                            startedAt = Instant.parse("2026-09-20T07:00:00Z"),
                        ),
                    )
                },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.HISTORY_SET_DELTA)
            .assertTextContains("same as last time")
    }

    @Test
    fun withoutAPreviousTraining_thereIsNoComparison() {
        setScreen(uiState = state)

        composeTestRule.onNodeWithTag(TestTags.HISTORY_VS_LAST_TIME).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.HISTORY_SET_DELTA).assertDoesNotExist()
    }

    private fun setScreen(
        uiState: WorkoutDetailUiState = state,
        onUpdateSet: (String, Int, Long, Int?, String?, SetType, Long, Int?) -> Unit =
            { _, _, _, _, _, _, _, _ -> },
        onDeleteSet: (String) -> Unit = {},
        onRateExercise: (String, Level?, List<JointPain>) -> Unit = { _, _, _ -> },
        onDeleteWorkout: () -> Unit = {},
        onMoveToDay: (LocalDate) -> Unit = {},
        onOpenExerciseTrends: (String) -> Unit = {},
        savedTemplate: String? = null,
        onSaveAsTemplate: (String) -> Unit = {},
        onOpenTemplate: (String) -> Unit = {},
        programs: List<WorkoutProgram> = emptyList(),
        onScheduleTemplate: (String, DayOfWeek?) -> Unit = { _, _ -> },
        movedDay: LocalDate? = null,
        setWriteOutcome: androidx.compose.runtime.MutableState<WriteOutcome<String>?>? = null,
    ) {
        composeTestRule.setContent {
            WorkoutDetailScreen(
                state = uiState,
                onUpdateSet = onUpdateSet,
                onDeleteSet = onDeleteSet,
                onRateExercise = onRateExercise,
                onDeleteWorkout = onDeleteWorkout,
                onMoveToDay = onMoveToDay,
                onOpenExerciseTrends = onOpenExerciseTrends,
                savedTemplate = savedTemplate,
                onSaveAsTemplate = onSaveAsTemplate,
                onOpenTemplate = onOpenTemplate,
                programs = programs,
                onScheduleTemplate = onScheduleTemplate,
                movedDay = movedDay,
                setWriteOutcome = setWriteOutcome?.value,
                onDismissMovedDay = {},
                onBack = {},
                onDismissSavedTemplate = {},
            )
        }
    }

    @Test
    fun theStepOfAPastSetsExercise_reachesItsEditor() {
        // ROADMAP B65: the ± buttons in the workout move by the movement's own step, and the same set
        // corrected from history has to step the same way — the editor was never given the step, so it
        // always moved by the unit's. + on a 5 kg-step exercise is 105 kg, not 102.5.
        var saved: Long? = null
        setScreen(
            uiState = state.copy(
                exercises = listOf(
                    state.exercises.first().copy(
                        sets = listOf(
                            HistorySet(id = "set1", reps = 5, weightGrams = 100_000, stepGrams = 5_000L),
                        ),
                    ),
                ),
            ),
            onUpdateSet = { _, _, weight, _, _, _, _, _ -> saved = weight },
        )

        editWorkout()
        composeTestRule.onNodeWithTag(TestTags.SET_ROW, useUnmergedTree = true).performClick()
        composeTestRule.onNodeWithTag(TestTags.SET_EDIT_INCREASE_WEIGHT).performClick()
        composeTestRule.onNodeWithTag(TestTags.SET_SAVE).performClick()

        assertEquals(105_000L, saved)
    }

    @Test
    fun aSecondIdenticalWriteFailure_isSaidAgain() {
        // B462/N323: the production effect is keyed on the error; this drives the screen, not only the
        // ViewModel, and shows that clearing after one snackbar lets the identical sentence return.
        val failure = mutableStateOf<DataError?>(null)
        var dismissals = 0
        composeTestRule.setContent {
            WorkoutDetailScreen(
                state = state.copy(error = failure.value),
                onUpdateSet = { _, _, _, _, _, _, _, _ -> },
                onDeleteSet = {},
                onRateExercise = { _, _, _ -> },
                onDeleteWorkout = {},
                onMoveToDay = {},
                onBack = {},
                onOpenExerciseTrends = {},
                onSaveAsTemplate = {},
                onDismissSavedTemplate = {},
                onOpenTemplate = {},
                onScheduleTemplate = { _, _ -> },
                onDismissMovedDay = {},
                onDismissError = {
                    dismissals++
                    failure.value = null
                },
            )
        }

        failure.value = DataError.Storage(IllegalStateException("disk"))
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(6_000)
        composeTestRule.waitForIdle()
        assertEquals(1, dismissals)

        failure.value = DataError.Storage(IllegalStateException("disk"))
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(6_000)
        composeTestRule.waitForIdle()
        assertEquals(2, dismissals)
    }

    @Test
    fun aRotation_keepsTheSaveAsPlanDialogAndItsTypedName() {
        // N363: the flag and the typed name were plain remembers beside a saveable menu, so a rotation
        // closed the dialog and the lifter had to type the plan's name again.
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent {
            WorkoutDetailScreen(
                state = state,
                onUpdateSet = { _, _, _, _, _, _, _, _ -> },
                onDeleteSet = {},
                onRateExercise = { _, _, _ -> },
                onDeleteWorkout = {},
                onMoveToDay = {},
                onBack = {},
                onOpenExerciseTrends = {},
                onSaveAsTemplate = {},
                onDismissSavedTemplate = {},
                onOpenTemplate = {},
                onScheduleTemplate = { _, _ -> },
                onDismissMovedDay = {},
            )
        }
        openMenu()
        composeTestRule.onNodeWithTag(TestTags.DETAIL_SAVE_AS_PLAN).performClick()
        composeTestRule.onNodeWithTag(TestTags.DETAIL_PLAN_NAME).performTextInput("Push day")

        tester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithTag(TestTags.DETAIL_PLAN_NAME).assertTextContains("Push day")
    }

    @Test
    fun aRotation_keepsTheHistorySetEditorOpen() {
        // B376: the host used to hold the open HistorySet in a plain remember, so a rotation closed the
        // editor before its saveable draft could be seen. The id is saveable now; the row is derived.
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent {
            WorkoutDetailScreen(
                state = state,
                onUpdateSet = { _, _, _, _, _, _, _, _ -> },
                onDeleteSet = {},
                onRateExercise = { _, _, _ -> },
                onDeleteWorkout = {},
                onMoveToDay = {},
                onBack = {},
                onOpenExerciseTrends = {},
                onSaveAsTemplate = {},
                onDismissSavedTemplate = {},
                onOpenTemplate = {},
                onScheduleTemplate = { _, _ -> },
                onDismissMovedDay = {},
            )
        }
        editWorkout()
        composeTestRule.onNodeWithText("100 kg × 5").performClick()
        composeTestRule.onNodeWithText("Edit set").assertIsDisplayed()

        tester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithText("Edit set").assertIsDisplayed()
    }

    @Test
    fun aRefusedHistorySetEdit_keepsTheEditorAndItsValue() {
        // B350: the dialog closes on Written(setId), not on the tap. A refusal has to leave the correction
        // on screen.
        val outcome = mutableStateOf<WriteOutcome<String>?>(null)
        var savedReps: Int? = null
        setScreen(
            onUpdateSet = { _, reps, _, _, _, _, _, _ ->
                savedReps = reps
                outcome.value = WriteOutcome.Refused("set1", DataError.Invalid("refused"))
            },
            setWriteOutcome = outcome,
        )
        editWorkout()
        composeTestRule.onNodeWithText("100 kg × 5").performClick()

        composeTestRule.onNodeWithTag(TestTags.SET_SAVE).performClick()

        assertEquals(5, savedReps)
        composeTestRule.onNodeWithText("Edit set").assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.SET_EDIT_REPS_FIELD).assertTextContains("5")
    }

    @Test
    fun rendersTheExerciseAndItsSet() {
        setScreen()

        composeTestRule.onNodeWithText("Back Squat").assertIsDisplayed()
        composeTestRule.onNodeWithText("100 kg × 5").assertIsDisplayed()
    }

    @Test
    fun theReadinessNote_ridesThroughHistory() {
        // N4: the note is captured while training, so history has to show it.
        setScreen(
            uiState = state.copy(
                session = state.session?.copy(readinessNote = "Slept badly, legs heavy"),
            ),
        )

        composeTestRule.onNodeWithText("Readiness").assertIsDisplayed()
        composeTestRule.onNodeWithText("Slept badly, legs heavy").assertIsDisplayed()
    }

    @Test
    fun withoutAReadinessNote_thereIsNoEmptyBlock() {
        setScreen()

        composeTestRule.onNodeWithText("Readiness").assertDoesNotExist()
    }

    @Test
    fun theSoreMuscles_rideThroughHistory_besideTheNote() {
        // ROADMAP N62: the list is a fact about the session, so history shows it with the note it
        // was captured beside — one line per muscle, each with its own score.
        setScreen(
            uiState = state.copy(
                session = state.session?.copy(
                    readinessNote = "Slept badly",
                    soreMuscles = listOf(
                        SoreMuscle(MuscleGroup.QUADS, Level.VERY_HIGH),
                        SoreMuscle(MuscleGroup.CALVES, Level.MEDIUM),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Readiness.soreLine("QUADS"))
            .assertTextContains("Quads very high")
        composeTestRule.onNodeWithTag(TestTags.Readiness.soreLine("CALVES"))
            .assertTextContains("Calves medium")
    }

    @Test
    fun sorenessWithoutANote_stillDrawsTheBlock() {
        // Either half can stand alone: a lifter who names the muscles but writes nothing still
        // reported something, and hiding it would lose what they said.
        setScreen(
            uiState = state.copy(
                session = state.session?.copy(soreMuscles = listOf(SoreMuscle(MuscleGroup.CORE, Level.MEDIUM))),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Readiness.soreLine("CORE"))
            .assertTextContains("Core medium")
    }

    @Test
    fun aSetsRpeAndComment_areShownInHistory() {
        // N6: the workout row carries only a marker, so this is where the comment's
        // text actually lives.
        setScreen(
            uiState = state.copy(
                exercises = listOf(
                    HistoryExercise(
                        id = "se1",
                        exerciseId = "back-squat",
                        name = "Back Squat",
                        sets = listOf(
                            HistorySet(
                                id = "set1",
                                reps = 5,
                                weightGrams = 100_000,
                                rpeHalves = 16,
                                note = "Felt heavy",
                            ),
                        ),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithText("RPE 8").assertIsDisplayed()
        composeTestRule.onNodeWithText("Felt heavy").assertIsDisplayed()
    }

    @Test
    fun theWorkoutsOwnComment_isShownInHistory() {
        // ROADMAP N11: asked for once on Finish, and part of the record afterwards.
        setScreen(
            uiState = state.copy(
                session = state.session?.copy(notes = "Legs felt heavy all the way through"),
            ),
        )

        composeTestRule.onNodeWithText("Legs felt heavy all the way through").assertIsDisplayed()
    }

    @Test
    fun anExercisesFeelRatings_areShownInHistory() {
        // N8, N63: captured when the exercise was marked done, and editable from here.
        setScreen(
            uiState = state.copy(
                exercises = listOf(
                    HistoryExercise(
                        id = "se1",
                        exerciseId = "back-squat",
                        name = "Back Squat",
                        sets = emptyList(),
                        muscleFeel = Level.VERY_HIGH,
                        joints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.LOW)),
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Muscle feel very high · Left knee low").assertIsDisplayed()
    }

    @Test
    fun tappingTheFeelRow_opensTheRatingEditor() {
        setScreen()
        editWorkout()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_RATING_ROW, useUnmergedTree = true)
            .performClick()

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.HIGH)).assertExists()
    }

    @Test
    fun tappingASet_opensTheEditor() {
        // The whole point of P1.7: a mis-tap must be correctable from history — and since N84,
        // correctable once the workout's own *Edit workout* has been chosen.
        setScreen()
        editWorkout()

        composeTestRule.onNodeWithText("100 kg × 5").performClick()

        composeTestRule.onNodeWithText("Edit set").assertIsDisplayed()
    }

    @Test
    fun deletingAWorkout_asksFirst_andOnlyThenReports() {
        var deleted = false
        setScreen(onDeleteWorkout = { deleted = true })
        openMenu()

        composeTestRule.onNodeWithTag(TestTags.HISTORY_DETAIL_DELETE).performClick()

        // Still nothing deleted: a confirmation has to stand between the tap and
        // the deletion, because there is no undo in the app.
        composeTestRule.onNodeWithText("Delete this workout?").assertIsDisplayed()
        assert(!deleted) { "the workout was deleted before it was confirmed" }
    }

    @Test
    fun tappingALift_opensTrendsForTheLibraryExercise_notTheSessionsRow() {
        // The bug device verification found (N17): the row id is one workout's, while a
        // series exists only under the library's exercise id — so passing the row id is a
        // query that silently matches nothing, and the screen says "nothing recorded yet"
        // for a lift the user just did.
        val opened = mutableListOf<String>()
        setScreen(
            uiState = state.copy(
                exercises = listOf(
                    HistoryExercise(
                        id = "se1",
                        exerciseId = "back-squat",
                        name = "Back Squat",
                        sets = listOf(HistorySet(id = "set1", reps = 5, weightGrams = 100_000L)),
                    ),
                ),
            ),
            onOpenExerciseTrends = { opened += it },
        )

        composeTestRule.onNodeWithTag(TestTags.historyExerciseTrends("se1")).performClick()

        assertEquals(listOf("back-squat"), opened)
    }
}

/** True when the node's click action carries an accessibility label. */
private fun hasClickLabel(): SemanticsMatcher = SemanticsMatcher("has a click label") { node ->
    node.config.getOrNull(SemanticsActions.OnClick)?.label != null
}
