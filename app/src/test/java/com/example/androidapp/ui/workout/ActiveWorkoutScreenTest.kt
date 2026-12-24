package com.example.androidapp.ui.workout

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.Load
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.Activity
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.PendingProgression
import com.example.androidapp.domain.model.PersonalRecordMoment
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionMiss
import com.example.androidapp.domain.model.ProgressionOffer
import com.example.androidapp.domain.model.ProgressionPerformance
import com.example.androidapp.domain.model.ProgressionPlanSet
import com.example.androidapp.domain.model.ProgressionPrompt
import com.example.androidapp.domain.model.ProgressionSetPrompt
import com.example.androidapp.domain.model.ProgressionStep
import com.example.androidapp.domain.model.RecoveryHold
import com.example.androidapp.domain.model.RungPreview
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.VolumeReason
import com.example.androidapp.domain.model.VolumeSuggestion
import com.example.androidapp.domain.model.jointSiteKey
import com.example.androidapp.domain.model.pendingProgressionFor
import com.example.androidapp.domain.repository.TemplateSetEdit
import com.example.androidapp.ui.components.SetEdit
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.components.WriteOutcome
import com.example.androidapp.ui.theme.Typography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The active workout screen (closing the testing gap the roadmap names).
 *
 * The stateless composable with a fixed state, so this covers what the ViewModel
 * tests cannot see: that "Done" and "Reopen" are the right way round, that a done
 * exercise really loses its Log set button, and that its sets stop being tappable.
 */
@RunWith(AndroidJUnit4::class)
class ActiveWorkoutScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /**
     * The screen's events, grouped: one flat parameter per callback stops reading as
     * a call site long before it stops compiling.
     */
    private data class Actions(
        val onFinishExercise: (String) -> Unit = {},
        val onToggleProgression: (String, ProgressionDirection) -> Unit = { _, _ -> },
        val onSelectAllProgression: (ProgressionDirection) -> Unit = {},
        val onConfirmProgression: () -> Unit = {},
        val onDismissProgression: () -> Unit = {},
        val onMoveExercise: (String, Int) -> Unit = { _, _ -> },
        val onReopenExercise: (String) -> Unit = {},
        /** The running session's way into one exercise's own screen (ROADMAP N234). */
        val onOpenExercise: (String) -> Unit = {},
        val onSubstituteExercise: (String) -> Unit = {},
        val onRemoveExercise: (String) -> Unit = {},
        val onRateExercise: (String, Level?, List<JointPain>) -> Unit = { _, _, _ -> },
        val onFinish: (String?) -> Unit = {},
        val onLogSet: (String, SetEdit) -> Unit = { _, _ -> },
        val onToggleSuperset: (String) -> Unit = {},
        val onDiscard: () -> Unit = {},
        val onAddExercise: () -> Unit = {},
        val onSetActivity: (Activity?) -> Unit = {},
        val onSetActivityMetrics: (Int?, Long?) -> Unit = { _, _ -> },
        val onDismissStallNotice: () -> Unit = {},
        val onEnterBodyweight: (Long) -> Unit = {},
        val onDismissBodyweight: () -> Unit = {},
        val onSelectEveryProgression: () -> Unit = {},
    )

    /** The last set edit's answer, or null for "nothing has been written yet" (B284). */
    private val setWriteOutcome = mutableStateOf<WriteOutcome<String>?>(null)

    private fun setScreen(
        state: ActiveWorkoutUiState,
        actions: Actions = Actions(),
        personalRecord: PersonalRecordMoment? = null,
        /** The reason a *Done* wrote nothing, or null (ROADMAP N377). */
        recoveryHold: RecoveryHoldMoment? = null,
        onDismissRecoveryHold: () -> Unit = {},
        /** The severe joint pain the finish asks about, or null (ROADMAP N377). */
        recoveryNotice: List<RecoveryNotice>? = null,
        onDismissRecovery: () -> Unit = {},
        onDeloadRecovery: (RecoveryNotice) -> Unit = {},
        onReplaceRecovery: (RecoveryNotice) -> Unit = {},
        countsAgainstProgram: Boolean = false,
        restTimerEnabled: Boolean = true,
        defaultRestSeconds: Int = 90,
        activityMetricsSavedToken: Int = 0,
        onDismissActivityMetricsNotice: (Int) -> Unit = {},
        /**
         * The superset callback, passed directly rather than through [Actions] because the screen
         * silences it for the first row (B28): a test that needs the entry on row 0 has to be able to
         * say so, which is what N53's move into the overflow made worth asserting.
         */
        onToggleSuperset: (String) -> Unit = actions.onToggleSuperset,
        /**
         * The frozen progression question, or null (ROADMAP N74). It is the ViewModel's state rather
         * than the screen's, so a test hands in exactly the question it wants drawn.
         */
        pendingProgression: PendingProgression? = null,
        /** The finish's earned set, or null (N311, B445). */
        volumeSuggestion: VolumeSuggestion? = null,
        volumeUndo: String? = null,
        onAddVolume: () -> Unit = {},
        onDismissVolume: () -> Unit = {},
        onUndoVolume: () -> Unit = {},
        onDismissVolumeUndo: () -> Unit = {},
        calibrationReadFailed: Boolean = false,
        onDismissCalibrationReadError: () -> Unit = {},
        /** The auto-progression note to draw, or null (N389). */
        autoStep: AutoProgressionMoment? = null,
        onEditAutoStep: () -> Unit = {},
        onDismissAutoStep: () -> Unit = {},
        /** The font scale the screen is laid out at (N390); the default is the test device's. */
        fontScale: Float = 1f,
    ) {
        composeTestRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = fontScale),
            ) {
                ActiveWorkoutScreen(
                    setWriteOutcome = setWriteOutcome.value,
                    state = state,
                    clock = remember { mutableStateOf(WorkoutClock()) },
                    onAddExercise = actions.onAddExercise,
                    onSetActivity = actions.onSetActivity,
                    onSetActivityMetrics = actions.onSetActivityMetrics,
                    activityMetricsSavedToken = activityMetricsSavedToken,
                    onDismissActivityMetricsNotice = onDismissActivityMetricsNotice,
                    onLogSet = actions.onLogSet,
                    onToggleSuperset = onToggleSuperset,
                    personalRecord = personalRecord,
                    recoveryHold = recoveryHold,
                    onDismissRecoveryHold = onDismissRecoveryHold,
                    recoveryNotice = recoveryNotice,
                    onDismissRecovery = onDismissRecovery,
                    onDeloadRecovery = onDeloadRecovery,
                    onReplaceRecovery = onReplaceRecovery,
                    onUpdateSet = { _, _, _, _, _, _, _, _ -> },
                    onRemoveExercise = actions.onRemoveExercise,
                    onMoveExercise = actions.onMoveExercise,
                    onRateExercise = actions.onRateExercise,
                    onFinish = actions.onFinish,
                    onFinishExercise = actions.onFinishExercise,
                    onReopenExercise = actions.onReopenExercise,
                    onOpenExercise = actions.onOpenExercise,
                    onSubstituteExercise = actions.onSubstituteExercise,
                    onDeleteSet = {},
                    onUndoDelete = {},
                    onDismissUndo = {},
                    onSkipRest = {},
                    onAdjustRest = {},
                    onSaveReadinessNote = {},
                    onUndoFinishExercise = {},
                    onDismissFinishUndo = {},
                    onDiscard = actions.onDiscard,
                    onBack = {},
                    countsAgainstProgram = countsAgainstProgram,
                    restTimerEnabled = restTimerEnabled,
                    defaultRestSeconds = defaultRestSeconds,
                    pendingProgression = pendingProgression,
                    volumeSuggestion = volumeSuggestion,
                    volumeUndo = volumeUndo,
                    onAddVolume = onAddVolume,
                    onDismissVolume = onDismissVolume,
                    onUndoVolume = onUndoVolume,
                    onDismissVolumeUndo = onDismissVolumeUndo,
                    onToggleProgression = actions.onToggleProgression,
                    onSelectAllProgression = actions.onSelectAllProgression,
                    onConfirmProgression = actions.onConfirmProgression,
                    onDismissProgression = actions.onDismissProgression,
                    onDismissStallNotice = actions.onDismissStallNotice,
                    onDeloadStall = {},
                    onReplaceStall = {},
                    calibrationNotice = null,
                    calibrationReadFailed = calibrationReadFailed,
                    onUseCalibration = {},
                    onSkipCalibration = {},
                    onDismissCalibrationReadError = onDismissCalibrationReadError,
                    onEnterBodyweight = actions.onEnterBodyweight,
                    onDismissBodyweight = actions.onDismissBodyweight,
                    onSelectEveryProgression = actions.onSelectEveryProgression,
                    autoStep = autoStep,
                    onEditAutoStep = onEditAutoStep,
                    onDismissAutoStep = onDismissAutoStep,
                )
            }
        }
    }

    /**
     * The finish's earned-set snackbar names the lift (B445).
     *
     * B443 removed the name from the shared card message and left this call passing a String into its
     * `%1$d`, so composing an extra-set suggestion threw. Both reasons are rendered here.
     */
    private fun earnedSet(reason: VolumeReason) = VolumeSuggestion(
        templateId = "t1",
        templateExerciseId = "te1",
        exerciseId = "back-squat",
        exerciseName = "Back Squat",
        reason = reason,
        plannedSets = 3,
        edit = TemplateSetEdit(
            role = SetType.NORMAL,
            targetWeightGrams = 100_000L,
            targetRepsMin = 5,
            targetRepsMax = 5,
        ),
    )

    @Test
    fun aFailedCalibrationRead_isSaidOnce() {
        // B452: the finish could not read the marked plans; the dialog says so and its OK lets the rest run.
        var dismissed = false
        setScreen(
            state = state(isFinished = true),
            calibrationReadFailed = true,
            onDismissCalibrationReadError = { dismissed = true },
        )

        composeTestRule.onNodeWithTag(TestTags.CALIBRATION_READ_ERROR).assertExists()
        composeTestRule.onNodeWithText("Some plans couldn't be checked", substring = true).assertExists()
        composeTestRule.onNodeWithTag(TestTags.CALIBRATION_READ_OK).performClick()

        assertTrue(dismissed)
    }

    @Test
    fun theEarnedSetSnackbar_namesTheLift_forAnExtraSet() {
        setScreen(state(isFinished = true), volumeSuggestion = earnedSet(VolumeReason.EXTRA_SET))

        composeTestRule.onNodeWithText(
            "Back Squat: both of the last two sessions logged one more set than the plan's 3. Add a set?",
            substring = true,
        ).assertExists()
    }

    @Test
    fun theEarnedSetSnackbar_namesTheLift_forAComfortablePlan() {
        setScreen(state(isFinished = true), volumeSuggestion = earnedSet(VolumeReason.COMFORTABLE))

        composeTestRule.onNodeWithText(
            "Back Squat: every set earned a step for three sessions. Add a set?",
            substring = true,
        ).assertExists()
    }

    @Test
    fun withTheRestTimerOff_theRestIsAFixedPrescription() {
        // ROADMAP N44: off is not "hide the number" — the exercise's own rest is shown as a fact,
        // with no countdown behind it.
        setScreen(state(isFinished = false), restTimerEnabled = false, defaultRestSeconds = 120)

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REST_PRESCRIPTION).assertExists()
        composeTestRule.onNodeWithText("Rest 2:00").assertExists()
    }

    @Test
    fun withTheRestTimerOn_thePrescriptionLabelIsNotDrawn() {
        // On, the countdown bar is the display; a second static copy of the same number would be
        // two answers to one question.
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REST_PRESCRIPTION).assertDoesNotExist()
    }

    @Test
    fun anOpenExercise_offersDone_andItsLogSetButton() {
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_DONE).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REOPEN).assertDoesNotExist()
        // The fields stating the next set, and the button that writes them (N59).
        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD).assertExists()
        composeTestRule.onNodeWithText("Log set").assertExists()
        // N5's cue, on the screen it was added for. Existence rather than "displayed": the block is
        // taller than Robolectric's window now that Done sits at its foot (N69), and the click above
        // scrolls the cue out of view.
        composeTestRule.onNodeWithText("Brace, sit back").assertExists()
    }

    @Test
    fun aDoneExercise_hidesLogSet_andOffersReopen() {
        setScreen(state(isFinished = true))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REOPEN).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_DONE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_FINISHED_LABEL).assertIsDisplayed()
        // The accident N7 exists to prevent: no way to add another set, and no fields stating one.
        composeTestRule.onNodeWithTag(TestTags.SET_LOG).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD).assertDoesNotExist()
    }

    @Test
    fun anExerciseWithNothingLogged_isNotOfferedDone() {
        // ROADMAP N69: *Done* says the work is over, and there is no work before a set exists. The way
        // past an exercise you did not do is the overflow's Remove, which asks before it takes.
        setScreen(state(isFinished = false, sets = emptyList()))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_DONE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REOPEN).assertDoesNotExist()
        // Still open, and still able to log: it simply has nothing to finish yet.
        composeTestRule.onNodeWithTag(TestTags.SET_LOG).assertExists()
    }

    @Test
    fun done_isAtTheFoot_ofTheExercise() {
        // N69 moved the action off the header, where it read as part of the title. It now comes after
        // everything that belongs to the exercise — the next-set fields above it included.
        setScreen(state(isFinished = false))

        val fields = composeTestRule.onNodeWithTag(TestTags.SET_LOG).getUnclippedBoundsInRoot()
        val done = composeTestRule.onNodeWithTag(TestTags.EXERCISE_DONE).getUnclippedBoundsInRoot()

        assertTrue(
            "Done must sit at the exercise's foot, below the fields it follows",
            done.top >= fields.bottom,
        )
    }

    @Test
    fun theWorkoutOverflow_holdsOnlyTheDiscard() {
        // ROADMAP N87: the plans left the logger's overflow, because mid-workout it is the logger's own
        // business and home's start bar reaches both lists without ending the session. What is left is
        // the one write this screen owns, so the menu that used to be a way out is a way to discard.
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_MENU).performClick()

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD).assertIsDisplayed()
        composeTestRule.onNodeWithText("Templates").assertDoesNotExist()
        composeTestRule.onNodeWithText("Programs").assertDoesNotExist()
    }

    @Test
    fun theWeightSteppers_moveByTheMovementsOwnStep() {
        // ROADMAP N77: a machine that jumps 5 kg is edited in 5 kg steps rather than the unit's 2.5,
        // which is the whole reason the step stopped being a constant pair.
        setScreen(state(isFinished = false, stepGrams = 5_000L))

        composeTestRule.onNodeWithTag(TestTags.SET_INCREASE_WEIGHT)
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD)
            .assertTextContains("105", substring = true)
    }

    @Test
    fun done_sitsBesideTheRatingRow_atItsHeight() {
        // ROADMAP N76: the action and the rating are one closing decision, so *Done* sits at the rating
        // row's end and inside its band rather than eight points under it.
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_DONE).performScrollTo()

        val rating = composeTestRule.onNodeWithTag(TestTags.EXERCISE_RATING_ROW).getUnclippedBoundsInRoot()
        val done = composeTestRule.onNodeWithTag(TestTags.EXERCISE_DONE).getUnclippedBoundsInRoot()
        assertTrue("Done must sit at the rating row's end, not under it", done.left >= rating.right)
        assertTrue(
            "and within that row's height, so the two read as one line",
            done.top < rating.bottom && rating.top < done.bottom,
        )
    }

    @Test
    fun withNothingLogged_theRatingRow_stillHoldsTheWidth() {
        // N69 leaves the action out entirely until a set exists; the rating keeps the row, and it is
        // the whole of it rather than a half waiting for a button that is not coming (N76).
        setScreen(state(isFinished = false, sets = emptyList()))

        val rating = composeTestRule.onNodeWithTag(TestTags.EXERCISE_RATING_ROW).getUnclippedBoundsInRoot()
        val list = composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST).getUnclippedBoundsInRoot()

        assertTrue(
            "the rating row spans the exercise block",
            (rating.right - rating.left) > (list.right - list.left) / 2,
        )
    }

    @Test
    fun withAPlan_tappingDone_asksTheViewModelToFinish_ratherThanOpeningAnythingItself() {
        // ROADMAP N74: whether a question opens is the ViewModel's call, because the offer is read
        // from the plan and the session — so the screen's Done button only reports the tap, and the
        // question is drawn from the frozen state it is handed back.
        var finished: String? = null
        setScreen(
            state(isFinished = false, progression = plannedPrompt()),
            actions = Actions(onFinishExercise = { finished = it }),
        )

        clickExerciseAction(TestTags.EXERCISE_DONE)

        assertEquals("se1", finished)
        composeTestRule.onNodeWithTag(TestTags.Progression.CONFIRM).assertDoesNotExist()
    }

    @Test
    fun anOpenQuestion_isDrawn_andDeclining_reportsItself() {
        var dismissed = false
        setScreen(
            state(isFinished = false, progression = earnedPrompt()),
            actions = Actions(onDismissProgression = { dismissed = true }),
            pendingProgression = question(),
        )

        composeTestRule.onNodeWithTag(TestTags.Progression.set("ts-0")).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Progression.NOT_NOW).performClick()

        assertTrue("declining reports itself rather than finishing here", dismissed)
    }

    @Test
    fun withNoPlan_tappingDone_onlyFinishesTheExercise() {
        // N50: no plan means no next step to decide, so the ViewModel finishes and nothing opens.
        // N8: leaving the exercise never asks how it felt — the rating is the exercise's own row.
        var rated: Rounding? = null
        var finished: String? = null
        setScreen(
            state(isFinished = false),
            actions = Actions(
                onRateExercise = { id, feel, joints -> rated = Rounding(id, feel, joints) },
                onFinishExercise = { finished = it },
            ),
        )

        clickExerciseAction(TestTags.EXERCISE_DONE)

        composeTestRule.onNodeWithTag(TestTags.Progression.CONFIRM).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).assertDoesNotExist()
        assertEquals("Done writes nothing", null, rated)
        assertEquals("se1", finished)
    }

    @Test
    fun aQuestionWithNoFrozenState_isNeverDrawn() {
        // ROADMAP N66: the question is a preference, and the ViewModel does not freeze one when it is
        // off — a screen with nothing frozen has nothing to draw.
        var rated: Rounding? = null
        setScreen(
            state(isFinished = false, progression = earnedPrompt()),
            actions = Actions(
                onRateExercise = { id, feel, joints -> rated = Rounding(id, feel, joints) },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Progression.CONFIRM).assertDoesNotExist()
        assertEquals("nothing in the prompt rates the exercise", null, rated)
    }

    @Test
    fun pickingAStep_reportsTheSetAndDirection_andConfirmingWritesThem() {
        var toggled: Pair<String, ProgressionDirection>? = null
        var confirmed = false
        setScreen(
            state(isFinished = false, progression = earnedPrompt()),
            actions = Actions(
                onToggleProgression = { setId, direction -> toggled = setId to direction },
                onConfirmProgression = { confirmed = true },
            ),
            pendingProgression = question(),
        )

        composeTestRule.onNodeWithTag(TestTags.Progression.reps("ts-0")).performClick()
        assertEquals("ts-0" to ProgressionDirection.REPS, toggled)
        assertFalse("a pick is not a write", confirmed)

        composeTestRule.onNodeWithTag(TestTags.Progression.CONFIRM).performClick()
        assertTrue(confirmed)
    }

    @Test
    fun theProgressionPrompt_doesNotOfferTheRating() {
        // N8: the rating belongs to the exercise's own row, so the prompt asks about the plan and
        // nothing else — nothing in it opens the rating dialog.
        var rated: Rounding? = null
        setScreen(
            state(isFinished = false, progression = earnedPrompt()),
            actions = Actions(
                onRateExercise = { id, feel, joints -> rated = Rounding(id, feel, joints) },
            ),
            pendingProgression = question(),
        )

        composeTestRule.onNodeWithTag(TestTags.Progression.set("ts-0")).assertExists()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).assertDoesNotExist()
        assertEquals("nothing in the prompt rates the exercise", null, rated)
    }

    @Test
    fun anAutoProgressionNote_isDrawnInTheExerciseItChanged() {
        // N389: the read-back belongs to the exercise the batch names, not the top of the screen. Two
        // rows are drawn so "inside" can be told apart from "the only exercise on screen".
        setScreen(
            stateWithTwoExercises(),
            autoStep = AutoProgressionMoment(
                sessionExerciseId = "se2",
                unit = WeightUnit.KILOGRAMS,
                sets = emptyList(),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST)
            .performScrollToNode(hasTestTag(TestTags.AUTO_PROGRESSION))
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION, useUnmergedTree = true)
            .assert(hasAnyAncestor(hasTestTag(TestTags.exerciseSection("se2"))))
    }

    @Test
    fun anAutoProgressionNote_forAnotherExercise_isNotDrawn() {
        // The id is the match, not the display name: a second row for the same movement cannot claim it.
        setScreen(
            state(isFinished = true),
            autoStep = AutoProgressionMoment(
                sessionExerciseId = "some-other-row",
                unit = WeightUnit.KILOGRAMS,
                sets = emptyList(),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION).assertDoesNotExist()
    }

    @Test
    fun anExerciseCanBeRated_beforeItIsDone() {
        // ROADMAP N10: the ratings used to be reachable only through the Done
        // prompt, which means recording how a set felt from memory, afterwards.
        var rated: Rounding? = null
        setScreen(
            state(isFinished = false),
            Actions(
                onRateExercise = { id, feel, joints ->
                    rated = Rounding(id, feel, joints)
                },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_RATING_ROW, useUnmergedTree = true)
            .performScrollTo()
            .performClick()
        // The inline rating is what this test is about: it opens on None (N381), so the feel is chosen
        // here explicitly and the joint is picked beside it.
        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.HIGH.name)).performClick()
        composeTestRule.onNodeWithTag(TestTags.Rating.JOINT_ADD).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointOption(jointSiteKey(Joint.ELBOW, Side.RIGHT)))
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(Rounding("se1", Level.HIGH, listOf(JointPain(Joint.ELBOW, Side.RIGHT, Level.LOW))), rated)
    }

    @Test
    fun anExerciseAlreadyRated_showsWhatItSaid() {
        setScreen(state(isFinished = false).copy(exercises = listOf(finishedRow(rated = true))))

        // N63: the picked joint and its own level ride in the same summary (N381 says it in words).
        composeTestRule.onNodeWithText("Muscle feel very high · Left knee low").assertExists()
    }

    @Test
    fun aDoneExercise_canStillBeRated() {
        // "At any time" includes after Done: the row is not tied to the prompt.
        var rated: Rounding? = null
        setScreen(
            state(isFinished = false).copy(exercises = listOf(finishedRow(rated = false))),
            Actions(
                onRateExercise = { id, feel, joints ->
                    rated = Rounding(id, feel, joints)
                },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_RATING_ROW, useUnmergedTree = true)
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.MEDIUM.name)).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(Rounding("se1", Level.MEDIUM, emptyList()), rated)
    }

    /** What the screen reports when a rating is saved outside the Done prompt. */
    private data class Rounding(
        val id: String,
        val muscleFeel: Level?,
        val joints: List<JointPain>,
    )

    private fun finishedRow(rated: Boolean) = SessionExerciseRow(
        id = "se1",
        exerciseId = "back-squat",
        name = "Back Squat",
        subtitle = "Quads · Barbell",
        isFinished = true,
        muscleFeel = if (rated) Level.VERY_HIGH else null,
        joints = if (rated) listOf(JointPain(Joint.KNEE, Side.LEFT, Level.LOW)) else emptyList(),
        sets = listOf(SetRow(id = "set1", number = 1, reps = 5, weightGrams = 100_000)),
        suggestion = SetSuggestion(reps = 5, weightGrams = 100_000),
    )

    @Test
    fun theNextSet_statesOneSourceForItsNumbers() {
        // N376: the plan is the prescription and history is the fallback, so the line names one of them.
        setScreen(
            state = state(
                isFinished = false,
                suggestion = SetSuggestion(
                    reps = 5,
                    weightGrams = 100_000L,
                    reason = SuggestionReason(
                        planReps = 5,
                        planWeightGrams = 100_000L,
                        planRpeHalves = 16,
                    ),
                ),
            ),
        )

        composeTestRule
            .onNodeWithTag(TestTags.exerciseSuggestionReason("se1"))
            .assertExists()
        composeTestRule
            .onNodeWithText("Plan 5 reps @ 100 kg, RPE 8")
            .assertExists()
        composeTestRule
            .onNodeWithText("Last time", substring = true)
            .assertDoesNotExist()
    }

    @Test
    fun aPlanThatNamesOnlyItsEffort_readsWithoutAComma() {
        // N376: the plan part has no numbers but does name its RPE; the appended form would read "Plan , RPE 8".
        setScreen(
            state = state(
                isFinished = false,
                suggestion = SetSuggestion(
                    reps = 5,
                    weightGrams = 100_000L,
                    reason = SuggestionReason(planRpeHalves = 16),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Plan RPE 8").assertExists()
    }

    @Test
    fun aPlanThatNamesAHold_statesItsSeconds() {
        // N376: a hold plan states a target too — its time — rather than leaving the line to history.
        setScreen(
            state = state(
                isFinished = false,
                suggestion = SetSuggestion(
                    reps = 0,
                    weightGrams = 20_000L,
                    durationSeconds = 45,
                    reason = SuggestionReason(planDurationSeconds = 45, planWeightGrams = 20_000L),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Plan 0:45 · 20 kg").assertExists()
    }

    @Test
    fun aLastHold_statesItsSeconds() {
        setScreen(
            state = state(
                isFinished = false,
                suggestion = SetSuggestion(
                    reps = 0,
                    weightGrams = 20_000L,
                    durationSeconds = 45,
                    reason = SuggestionReason(
                        lastReps = 0,
                        lastWeightGrams = 20_000L,
                        lastDurationSeconds = 45,
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Last time 0:45 · 20 kg").assertExists()
    }

    @Test
    fun aPlanThatEarnedALoadStep_statesTheRepRangeAtTheNewLoad() {
        // B478: a 5–10 plan at 100 kg, answered at 10, progresses to 102.5 kg and restarts the range at
        // 5. The line said only "Plan 5 reps @ 102.5 kg", so the session looked like a fixed target and
        // the lifter could not see the ceiling the step had just reset to. The field still opens on 5;
        // the plan line names the range.
        setScreen(
            state = state(
                isFinished = false,
                suggestion = SetSuggestion(
                    reps = 5,
                    weightGrams = 102_500L,
                    reason = SuggestionReason(
                        planReps = 5,
                        planRepsMin = 5,
                        planRepsMax = 10,
                        planWeightGrams = 102_500L,
                    ),
                ),
            ),
        )

        composeTestRule
            .onNodeWithText("Plan 5–10 reps @ 102.5 kg")
            .assertExists()
    }

    @Test
    fun tappingReopen_reportsThatExercise() {
        var reopened: String? = null
        setScreen(state(isFinished = true), actions = Actions(onReopenExercise = { reopened = it }))

        clickExerciseAction(TestTags.EXERCISE_REOPEN)

        assertEquals("se1", reopened)
    }

    @Test
    fun finishing_asksForAComment_andPassesItOn() {
        // ROADMAP N11: the moment of finishing is when the reason is remembered.
        var finished: String? = null
        setScreen(state(isFinished = false), actions = Actions(onFinish = { note -> finished = note }))

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_FINISH).performClick()
        composeTestRule.onNodeWithTag(TestTags.WORKOUT_NOTE).performTextInput("Legs felt heavy")
        composeTestRule.onNodeWithTag(TestTags.WORKOUT_NOTE_SAVE).performClick()

        assertEquals("Legs felt heavy", finished)
    }

    @Test
    fun savingAnEmptyComment_stillFinishesTheWorkout() {
        // N391: one Save is the whole action, and an empty field writes no comment but still finishes.
        var finished: String? = null
        var called = false
        setScreen(
            state(isFinished = false),
            actions = Actions(onFinish = { note ->
                finished = note
                called = true
            })
        )

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_FINISH).performClick()
        composeTestRule.onNodeWithTag(TestTags.WORKOUT_NOTE_SAVE).performClick()

        assertTrue(called)
        assertNull(finished)
    }

    @Test
    fun theWorkoutsMenu_opensTheExercise_andTheSessionSurvivesIt() {
        // ROADMAP N234, which reverses N121. The alternative was left unstated: to look at a lift mid-session
        // you switch to Library, find the movement, open it and switch back — a larger interruption than two
        // deliberate taps in an overflow that sits at the block's corner, away from the set fields.
        var opened: String? = null
        setScreen(state(isFinished = false), actions = Actions(onOpenExercise = { opened = it }))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exerciseOpenExercise("se1")).performClick()

        assertEquals("the movement's own id, not the session exercise's", "back-squat", opened)
    }

    @Test
    fun anActivity_statesAndSavesItsDurationAndDistance() {
        // N293: the activity is a marker unless the lifter gives it numbers, and the numbers are optional.
        var duration: Int? = null
        var distance: Long? = null
        setScreen(
            state = state(
                isFinished = false,
                sets = emptyList(),
                activity = Activity.SWIMMING,
                activityDurationSeconds = 30 * 60,
                activityDistanceMeters = 1_500,
            ),
            actions = Actions(onSetActivityMetrics = { minutes, metres ->
                duration = minutes
                distance = metres
            }),
        )

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY_DURATION).performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY_DURATION).performTextInput("45")
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY_DISTANCE).performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY_DISTANCE).performTextInput("2.5")
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY_SAVE).performScrollTo().performClick()

        assertEquals(45 * 60, duration)
        assertEquals(2_500L, distance)
    }

    @Test
    fun savingActivityNumbers_confirmsTheWrite() {
        // N413: the duration and distance fields stay on screen after a save, so the tap needs a visible
        // answer beyond the unchanged fields.
        setScreen(
            state = state(
                isFinished = false,
                sets = emptyList(),
                activity = Activity.SWIMMING,
                activityDurationSeconds = 45 * 60,
                activityDistanceMeters = 2_500,
            ),
            activityMetricsSavedToken = 1,
        )

        composeTestRule.onNodeWithText("Activity numbers saved.").assertExists()
    }

    @Test
    fun anActivity_durationKeepsSubMinutePrecision() {
        var duration: Int? = null
        setScreen(
            state = state(
                isFinished = false,
                sets = emptyList(),
                activity = Activity.SWIMMING,
                activityDurationSeconds = 45,
            ),
            actions = Actions(onSetActivityMetrics = { seconds, _ -> duration = seconds }),
        )

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY_SAVE).performScrollTo().performClick()

        assertEquals(45, duration)
    }

    @Test
    fun substitutingAnExercise_picksTheRow_andOnlyBeforeASetExists() {
        // N291: the entry names the session row, and a row with a logged set cannot be reinterpreted.
        var substituted: String? = null
        setScreen(
            state = state(isFinished = false, sets = emptyList()),
            actions = Actions(onSubstituteExercise = { substituted = it }),
        )

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exerciseSubstitute("se1")).performClick()

        assertEquals("se1", substituted)
    }

    @Test
    fun aRowWithALoggedSet_hasNoSubstituteEntry() {
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exerciseSubstitute("se1")).assertDoesNotExist()
    }

    @Test
    fun removingAnExercise_asksFirst_andWritesNothingUntilConfirmed() {
        // ROADMAP B2: the removal has no undo, so the dialog is the guard — and N53 moved the action
        // into the exercise's own overflow without changing that.
        var removed: String? = null
        setScreen(state(isFinished = false), actions = Actions(onRemoveExercise = { removed = it }))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REMOVE).performClick()

        assert(removed == null) { "the tap removed the exercise before asking" }
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REMOVE_CONFIRM).assertExists()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REMOVE_CONFIRM).performClick()

        assert(removed == "se1") { "confirming did not remove the exercise, got $removed" }
    }

    @Test
    fun dismissingTheRemovalDialog_leavesTheExerciseInPlace() {
        var removed: String? = null
        setScreen(state(isFinished = false), actions = Actions(onRemoveExercise = { removed = it }))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REMOVE).performClick()
        // The dialog's other button: backing out must not remove anything.
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REMOVE_CANCEL).performClick()

        assert(removed == null) { "cancelling removed the exercise anyway" }
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REMOVE_CONFIRM).assertDoesNotExist()
    }

    @Test
    fun aWorkoutWithSets_discardsOnlyAfterAConfirmedPrompt() {
        // ROADMAP N41: a workout holding logged sets had no exit but Finish, which files it in
        // history. The destructive path now asks first and says what goes.
        var discarded = false
        setScreen(state(isFinished = false), actions = Actions(onDiscard = { discarded = true }))

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_MENU).performClick()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD).performClick()

        assertTrue("the tap discarded the workout before asking", !discarded)
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD_TEXT).assertExists()

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD_CONFIRM).performClick()

        assertTrue("confirming did not discard the workout", discarded)
    }

    @Test
    fun dismissingTheDiscardPrompt_keepsTheWorkout() {
        var discarded = false
        setScreen(state(isFinished = false), actions = Actions(onDiscard = { discarded = true }))

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_MENU).performClick()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD).performClick()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD_CANCEL).performClick()

        assertTrue("cancelling discarded the workout anyway", !discarded)
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD_CONFIRM).assertDoesNotExist()
    }

    @Test
    fun discardingAProgramWorkout_saysItCountsAsAMiss() {
        // P3.5: only a finished session settles an occurrence, so the prompt has to be honest that
        // dropping out is counted against the program rather than as no workout at all.
        setScreen(state = state(isFinished = false), countsAgainstProgram = true)

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_MENU).performClick()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD).performClick()

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD_PROGRAM).assertExists()
    }

    @Test
    fun discardingANonProgramWorkout_doesNotClaimAMiss() {
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_MENU).performClick()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD).performClick()

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD_PROGRAM).assertDoesNotExist()
    }

    @Test
    fun theEmptyWorkout_isDiscardedFromTheOverflow_withoutAPrompt() {
        // N41, N87 amended: the way out is in the same place whatever the session holds. An empty workout is
        // the one a mistap leaves open, so hiding the overflow left it with no way out but to add a movement
        // first — and the discard that *was* in the body is where only a lifter who scrolled would find it.
        var discarded = false
        setScreen(
            ActiveWorkoutUiState(isLoading = false, sessionId = "s1", exercises = emptyList()),
            actions = Actions(onDiscard = { discarded = true }),
        )

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_MENU).assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_MENU).performClick()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD).performClick()

        // N41's other half stands: nothing to lose, so nothing to ask — the dialog exists to name what a
        // discard costs, and this one costs nothing.
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_DISCARD_TEXT).assertDoesNotExist()
        assertTrue("the empty workout's discard did not reach the action", discarded)
    }

    @Test
    fun aDoneExercisesSet_cannotBeTapped() {
        setScreen(state(isFinished = true))

        // useUnmergedTree: the tag is on a child of a merging parent.
        composeTestRule.onNodeWithTag(TestTags.SET_ROW, useUnmergedTree = true)
            .assertHasNoClickAction()
    }

    @Test
    fun anOpenExercisesSet_isStillEditable() {
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.SET_ROW, useUnmergedTree = true)
            .assertHasClickAction()
    }

    @Test
    fun aWarmUpSet_isNotOfferedTheRpeField() {
        // ROADMAP N67: a warm-up carries no effort, so the field is absent rather than disabled — a
        // control that cannot write is worse than no control — and the role picker is what brings it
        // back.
        setScreen(
            state(
                isFinished = false,
                suggestion = SetSuggestion(reps = 5, weightGrams = 60_000, setType = SetType.WARMUP),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.SET_INCREASE_RPE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.SET_LOG).assertExists()
    }

    @Test
    fun aWorkingSet_isStillOfferedTheRpeField() {
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertExists()
    }

    @Test
    fun theRpeField_isItsOwnRow_aboveTheLogButton() {
        // ROADMAP N68: the ± pair shared a row with *Log set*, which squeezed the field into whatever
        // the button did not take and put the control that commits the set a thumb-width from the one
        // that states the effort. They are separate rows now, so the field ends above the button.
        setScreen(state(isFinished = false))

        val rpe = composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).getUnclippedBoundsInRoot()
        val log = composeTestRule.onNodeWithTag(TestTags.SET_LOG).getUnclippedBoundsInRoot()

        assertTrue(
            "the RPE field must end above the Log set button, not beside it",
            rpe.bottom <= log.top,
        )
    }

    @Test
    fun theSetEditor_opensOnALoggedSet_andCancelClosesIt() {
        // The editor is the *correction* path now that logging has its own fields (N59): tapping a
        // logged set still opens it, and Cancel still means nothing is written.
        setScreen(state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.SET_ROW, useUnmergedTree = true).performClick()
        composeTestRule.onNodeWithTag(TestTags.SET_SAVE).assertExists()

        composeTestRule.onNodeWithTag(TestTags.SET_CANCEL).performClick()
        composeTestRule.onNodeWithTag(TestTags.SET_SAVE).assertDoesNotExist()
    }

    @Test
    fun anExerciseReadInPounds_prefillsTheWeightInPounds() {
        // ROADMAP N64: the field is seeded in the unit it is later parsed in. Seeding kilograms and
        // parsing pounds turned a 60 kg plan into 60 lb — 27,216 g written to the log from a set the
        // lifter never touched, which is the one thing the unit was supposed never to change.
        setScreen(
            state(
                isFinished = false,
                suggestion = SetSuggestion(reps = 5, weightGrams = 60_000L),
                weightUnit = WeightUnit.POUNDS,
            ),
        )

        // 60 kg read in pounds, which is what *Log set* then parses back out of the field.
        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD).assertTextContains("132.3")
    }

    @Test
    fun aFailedAttempt_logsZeroReps_andNotAWorkingSet() {
        // N329: the log path can state the attempt with its load and no rep; the role, not a clamped 1,
        // is what reaches the write.
        val logged = mutableListOf<Pair<String, SetEdit>>()
        setScreen(
            state = state(isFinished = false),
            actions = Actions(onLogSet = { id, edit -> logged += id to edit }),
        )

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1")).performClick()
        composeTestRule.onNodeWithTag(
            TestTags.exercisePendingRole("se1", SetType.FAILED_ATTEMPT.name),
        ).performClick()

        composeTestRule.onNodeWithTag(TestTags.SET_REPS_FIELD)
            .assertTextContains("0 — no rep completed")
        composeTestRule.onNodeWithTag(TestTags.SET_LOG)
            .performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(0, logged.single().second.reps)
        assertEquals(SetType.FAILED_ATTEMPT, logged.single().second.setType)
    }

    @Test
    fun aPlannedWarmUp_promotedToAWorkingSet_statesThePlansEffortAgain() {
        // ROADMAP N67 with N59: the effort field is withheld for a warm-up, so returning the role to
        // one that records an effort has to state the plan's number again rather than leave *Not
        // recorded* under a caption that names it — and rather than log the set with no effort.
        setScreen(
            state(
                isFinished = false,
                suggestion = SetSuggestion(
                    reps = 5,
                    weightGrams = 100_000L,
                    setType = SetType.WARMUP,
                    targetRpeHalves = 16,
                ),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertDoesNotExist()

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1")).performClick()
        composeTestRule.onNodeWithTag(
            TestTags.exercisePendingRole("se1", SetType.NORMAL.name),
        ).performClick()

        // 16 halves, written the way a lifter writes it.
        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertTextContains("8")
    }

    /**
     * Taps the exercise's own action.
     *
     * Through its semantics rather than a touch, the way the set fields already are: N76 puts the
     * action at the right edge of the rating row, where this rule's small viewport has the scaffold's
     * extended FAB over it. Where the button *is* belongs to
     * [done_sitsBesideTheRatingRow_atItsHeight]; what these tests are about is the callback it reports.
     */
    private fun clickExerciseAction(tag: String) =
        composeTestRule.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)

    @Test
    fun theReadinessRow_scrollsWithTheWork_insteadOfSittingAboveIt() {
        // ROADMAP N82. The row sat in the fixed column above the list, so it stayed on screen for the
        // whole session while the exercises scrolled under it. `performScrollTo` looks for a scrollable
        // ancestor and fails when there is none, so this passes only while the row is an item of the
        // list itself — the fixed column had nothing to scroll it with.
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.READINESS_ROW).performScrollTo()
        composeTestRule.onNodeWithTag(TestTags.READINESS_ROW).assertExists()
    }

    @Test
    fun addExercise_isAnItemOfTheList_andStillReportsItself() {
        // ROADMAP N82: the extended FAB floated over the last rows, which is why that list carried 96 dp
        // of clearance for it. It is the list's own last item now, in Log set's shape and the colour the
        // FAB drew.
        var added = 0
        setScreen(state = state(isFinished = false), actions = Actions(onAddExercise = { added++ }))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST)
            .performScrollToNode(hasTestTag(TestTags.ACTIVE_WORKOUT_ADD_EXERCISE))
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ADD_EXERCISE).performClick()

        assertEquals(1, added)
    }

    @Test
    fun theEmptyWorkout_offersAddExercise_underItsOwnMessage() {
        // N82's edge: an empty session is drawn *instead of* the exercises, and the FAB was the only way
        // to put a first movement into one. The button is an item of the same list, so it is drawn under
        // that message as well.
        setScreen(
            state = ActiveWorkoutUiState(isLoading = false, sessionId = "s1", exercises = emptyList()),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST)
            .performScrollToNode(hasTestTag(TestTags.ACTIVE_WORKOUT_ADD_EXERCISE))

        // The name claims an order, so the order is asserted rather than left to the tag's presence (B77):
        // the empty message is drawn *instead of* the rows, and the action that answers it comes after it.
        val message = composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_EMPTY)
            .getUnclippedBoundsInRoot()
        val add = composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ADD_EXERCISE)
            .getUnclippedBoundsInRoot()

        assertTrue("the add button is not under the empty message", add.top >= message.bottom)
    }

    @Test
    fun anEmptyWorkout_offersAnActivity_asWellAsAMovement() {
        // N141: an activity is not a workout with a different label, and the row is offered only while there
        // is nothing to log — the two are never mixed.
        var picked: Activity? = null
        setScreen(
            state = ActiveWorkoutUiState(isLoading = false, sessionId = "s1", exercises = emptyList()),
            actions = Actions(onSetActivity = { picked = it }),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST)
            .performScrollToNode(hasTestTag(TestTags.ACTIVE_WORKOUT_ADD_ACTIVITY))
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ADD_ACTIVITY).performClick()
        composeTestRule.onNodeWithTag(TestTags.ACTIVITY_PICKER).assertExists()
        composeTestRule.onNodeWithTag(TestTags.activity(Activity.CYCLING)).performClick()

        assertEquals(Activity.CYCLING, picked)
    }

    @Test
    fun anActivity_holdsNoSets_andSaysSo() {
        // What is left of it is the day's own record: the readiness note and the comment asked for at the end.
        setScreen(
            state = ActiveWorkoutUiState(
                isLoading = false,
                sessionId = "s1",
                exercises = emptyList(),
                activity = Activity.SWIMMING,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY).assertExists()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ADD_EXERCISE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ADD_ACTIVITY).assertDoesNotExist()
    }

    @Test
    fun anActivity_canBeMadeAWorkoutAgain() {
        // A mispick would otherwise be a session with no sets that cannot be logged into.
        var cleared: Activity? = Activity.SWIMMING
        setScreen(
            state = ActiveWorkoutUiState(
                isLoading = false,
                sessionId = "s1",
                exercises = emptyList(),
                activity = Activity.SWIMMING,
            ),
            actions = Actions(onSetActivity = { cleared = it }),
        )

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ACTIVITY_CLEAR).performScrollTo().performClick()

        assertNull(cleared)
    }

    @Test
    fun aWorkoutWithWorkInIt_isOfferedNoActivity() {
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_ADD_ACTIVITY).assertDoesNotExist()
    }

    @Test
    fun anActivity_canBeFinished_withoutASet() {
        // B138: an activity holds no sets by construction, so a finish control gated on a logged set left
        // Discard — which **deletes** the session — as its only exit, and the activity never reached the
        // history or the adherence calendar.
        setScreen(
            state = ActiveWorkoutUiState(
                isLoading = false,
                sessionId = "s1",
                exercises = emptyList(),
                activity = Activity.SWIMMING,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_FINISH).assertIsEnabled()
    }

    @Test
    fun anEmptyWorkout_stillCannotBeFinished() {
        // The half of the rule N141 did **not** change: a workout with nothing logged is discarded, not
        // finished, so an empty session cannot be closed as a day's training.
        setScreen(state = ActiveWorkoutUiState(isLoading = false, sessionId = "s1", exercises = emptyList()))

        // B368: no silently disabled control. The action is absent until it can work, and the bar states why.
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_FINISH).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.ACTIVE_WORKOUT_FINISH_REASON)
            .assertTextEquals("Log a set to finish")
    }

    @Test
    fun aSetWithoutReps_namesTheReps() {
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.SET_REPS_FIELD).performTextClearance()

        composeTestRule.onNodeWithTag(TestTags.SET_LOG_REASON)
            .assertTextEquals("Enter reps to log this set.")
    }

    @Test
    fun aTimedSetWithoutAHold_namesTheHold() {
        setScreen(
            state = state(
                isFinished = false,
                isTimed = true,
                suggestion = SetSuggestion(reps = 0, weightGrams = 0, durationSeconds = 60),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.SET_DURATION_FIELD).performTextClearance()

        composeTestRule.onNodeWithTag(TestTags.SET_LOG_REASON)
            .assertTextEquals("Enter a hold to log this set.")
    }

    @Test
    fun anIncompleteSet_saysWhatIsMissing_besideLogSet() {
        // B368: the disabled button keeps its place, and the line under it names the missing value.
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD).performTextClearance()

        composeTestRule.onNodeWithTag(TestTags.SET_LOG).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(TestTags.SET_LOG_REASON)
            .assertTextEquals("Enter a weight to log this set.")
    }

    private fun state(
        isFinished: Boolean,
        /**
         * What *Done* opens with (ROADMAP N50). Empty by default, which is the no-plan case: Done is
         * then the rating prompt (N8). A test that wants the progression prompt passes one with a plan
         * — [plannedPrompt] or [earnedPrompt].
         */
        progression: ProgressionPrompt = ProgressionPrompt(),
        /** What the next-set fields open on (N59); a warm-up role withholds the RPE field (N67). */
        suggestion: SetSuggestion = SetSuggestion(reps = 5, weightGrams = 100_000),
        /** What the exercise has logged; empty is the state *Done* is withheld in (N69). */
        sets: List<SetRow> = listOf(SetRow(id = "set1", number = 1, reps = 5, weightGrams = 100_000)),
        /** The unit this exercise's numbers read in (ROADMAP N64). */
        weightUnit: WeightUnit = WeightUnit.KILOGRAMS,
        /** The library exercise's own weight step, or null for the unit's (ROADMAP N77). */
        stepGrams: Long? = null,
        /** A held movement, so the next-set fields state a duration instead of reps (N220). */
        isTimed: Boolean = false,
        activity: Activity? = null,
        activityDurationSeconds: Int? = null,
        activityDistanceMeters: Long? = null,
    ) = ActiveWorkoutUiState(
        isLoading = false,
        sessionId = "s1",
        startedAt = "07:42",
        activity = activity,
        activityDurationSeconds = activityDurationSeconds,
        activityDistanceMeters = activityDistanceMeters,
        exercises = if (activity != null) {
            emptyList()
        } else {
            listOf(
                SessionExerciseRow(
                    id = "se1",
                    exerciseId = "back-squat",
                    name = "Back Squat",
                    subtitle = "Quads · Barbell",
                    techniqueNote = "Brace, sit back",
                    isFinished = isFinished,
                    sets = sets,
                    suggestion = suggestion,
                    progression = progression,
                    weightUnit = weightUnit,
                    stepGrams = stepGrams,
                    isTimed = isTimed,
                ),
            )
        },
    )

    /**
     * Two exercise blocks, so "inside the second" is a claim the screen can fail (N389).
     *
     * The second has no sets: the note is drawn whether the exercise was trained, and an empty block
     * keeps the row short enough to scroll to in the test window.
     */
    private fun stateWithTwoExercises(): ActiveWorkoutUiState {
        val base = state(isFinished = false)
        val first = base.exercises.single()
        val second = first.copy(
            id = "se2",
            exerciseId = "bench-press",
            name = "Bench Press",
            subtitle = "Chest · Barbell",
            techniqueNote = null,
            sets = emptyList(),
        )
        return base.copy(exercises = listOf(first, second))
    }

    /**
     * One exercise whose plan exists but earned no step: the prompt states it and offers nothing, so a
     * test that wants the prompt can pass this rather than the earned one (N50).
     */
    private fun plannedPrompt(): ProgressionPrompt = ProgressionPrompt(
        sets = listOf(
            ProgressionSetPrompt(
                planned = planSet(),
                performed = ProgressionPerformance(reps = 5, weightGrams = 100_000L, rpeHalves = 8),
                miss = ProgressionMiss.TOPPED_OUT,
            ),
        ),
    )

    /** One exercise whose plan asked 5 reps at RPE 8 and whose session answered at 7 (N50, N74). */
    private fun earnedPrompt(): ProgressionPrompt = ProgressionPrompt(
        sets = listOf(
            ProgressionSetPrompt(
                planned = planSet(),
                performed = ProgressionPerformance(reps = 5, weightGrams = 100_000L, rpeHalves = 7),
                offer = ProgressionOffer(
                    set = planSet(),
                    reps = ProgressionStep(5, 6),
                    load = ProgressionStep(100_000L, 102_500L),
                ),
            ),
        ),
    )

    /**
     * The question the ViewModel would have frozen for [earnedPrompt] (ROADMAP N74).
     *
     * Built through the same domain factory the ViewModel uses, so what the screen draws is what it
     * would really be handed rather than a hand-made shape that agrees with nothing.
     */
    private fun question(): PendingProgression = pendingProgressionFor(
        sessionExerciseId = "se1",
        exerciseName = "Back Squat",
        unit = WeightUnit.KILOGRAMS,
        prompt = earnedPrompt(),
    )

    private fun planSet() = ProgressionPlanSet(
        setId = "ts-0",
        setIndex = 0,
        targetWeightGrams = 100_000L,
        targetRepsMin = 5,
        targetRepsMax = 8,
        targetRpeHalves = 8,
    )

    @Test
    fun theNextSet_isStatedByFields_andLogWriteOutcomesThem() {
        // ROADMAP N59: the values are on screen before anything is written, and the button beside
        // them writes exactly those values — B7's display-agrees-with-storage, back on this path.
        val logged = mutableListOf<Pair<String, SetEdit>>()
        setScreen(
            state = state(isFinished = false),
            actions = Actions(onLogSet = { id, edit -> logged += id to edit }),
        )

        // Stated before any tap, and nothing is written by looking at them.
        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD).assertExists()
        composeTestRule.onNodeWithTag(TestTags.SET_REPS_FIELD).assertExists()
        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertExists()
        assertEquals(emptyList<Pair<String, SetEdit>>(), logged)

        // The button is the whole of the commit, so the click is sent as its own action rather than
        // as a touch: the fields put it at the fold of this test's small surface, where a touch at
        // its centre lands outside the list's viewport and is dropped.
        composeTestRule.onNodeWithTag(TestTags.SET_LOG).assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(1, logged.size)
        assertEquals("se1", logged.single().first)
        assertEquals(5, logged.single().second.reps)
        assertEquals(100_000L, logged.single().second.weightGrams)
    }

    @Test
    fun editingAField_beforeLogging_writesTheEditedValue() {
        // The point of stating the set on the screen: a set that differs from the prefill is changed
        // *before* the write, so nothing is logged and then corrected (N59).
        val logged = mutableListOf<SetEdit>()
        setScreen(
            state = state(isFinished = false),
            actions = Actions(onLogSet = { _, edit -> logged += edit }),
        )

        composeTestRule.onNodeWithTag(TestTags.SET_REPS_FIELD).performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.SET_REPS_FIELD).performTextInput("7")
        composeTestRule.onNodeWithTag(TestTags.SET_LOG).performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf(7), logged.map { it.reps })
    }

    @Test
    fun theInlineSteppers_moveTheFieldsTheyState() {
        // The logging path's own controls (N59), each addressed by its own tag: the correction dialog
        // states a set that exists and no longer shares these names, so one tag names one control (D4).
        setScreen(state = state(isFinished = false))

        // Sent as semantics actions rather than touches: the fields sit at the fold of this test's
        // small surface, where a touch at a control's centre can land outside the list's viewport.
        composeTestRule.onNodeWithTag(TestTags.SET_INCREASE_WEIGHT)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD).assertTextContains("102.5")
        composeTestRule.onNodeWithTag(TestTags.SET_DECREASE_WEIGHT)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithTag(TestTags.SET_WEIGHT_FIELD).assertTextContains("100")

        composeTestRule.onNodeWithTag(TestTags.SET_DECREASE_REPS)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithTag(TestTags.SET_REPS_FIELD).assertTextContains("4")

        // No plan names an effort here, so the stepper opens on the default 9.0.
        composeTestRule.onNodeWithTag(TestTags.SET_DECREASE_RPE)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertTextEquals("8.5")
    }

    @Test
    fun theFirstSet_cannotBeArmedWithARung() {
        // ROADMAP B64: the picker offers only what the write boundary accepts — a control that cannot
        // write is worse than no control (N67). A drop or a cluster hangs off the set above it, and the
        // first set of an exercise has none.
        setScreen(state = state(isFinished = false, sets = emptyList()))

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1")).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.DROP.name))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.CLUSTER.name))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.PARTIAL.name))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.NORMAL.name))
            .assertExists()
    }

    @Test
    fun aSetAboveAWorkingSet_canBeArmedWithARung() {
        // The other half, so the absence above reads as the position rather than as rungs being hidden
        // everywhere: one working set logged is an anchor, and the same picker offers both roles.
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1")).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.DROP.name))
            .assertExists()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.CLUSTER.name))
            .assertExists()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.PARTIAL.name))
            .assertExists()
    }

    @Test
    fun aHeldMovement_cannotBeArmedWithARoleThatCountsReps() {
        // N220 with N79/N329: a hold states seconds and no reps, so the picker withholds the two roles
        // whose meaning is a rep count — the failed attempt and the partial-reps set. The load rungs
        // stay offered: a hold can still carry a load, which is what those roles are about.
        setScreen(state = state(isFinished = false, isTimed = true))

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1")).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.FAILED_ATTEMPT.name))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.PARTIAL.name))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.DROP.name))
            .assertExists()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", SetType.NORMAL.name))
            .assertExists()
    }

    @Test
    fun theRole_isChosenInline_beforeTheWrite() {
        // N19's picker moved out of the dialog rather than away: the role is still one set's
        // decision, still made before the set is written, and still cleared by the write.
        val logged = mutableListOf<Pair<String, SetType>>()
        setScreen(
            state = state(isFinished = false),
            actions = Actions(onLogSet = { id, edit -> logged += id to edit.setType }),
        )

        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1")).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(TestTags.exercisePendingRole("se1", "WARMUP")).performClick()
        composeTestRule.onNodeWithTag(TestTags.SET_LOG).performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf("se1" to SetType.WARMUP), logged)
    }

    @Test
    fun pastThePlannedWork_theControlStillLogs_theExtraSet() {
        // N52 changes the label and adds a notice; writing an extra set is what the control still
        // does, so nothing about it closes.
        var logged = false
        setScreen(
            state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 3, planned = 3))),
            actions = Actions(onLogSet = { _, _ -> logged = true }),
        )

        composeTestRule.onNodeWithText("Log extra set").assertExists()
        composeTestRule.onNodeWithTag(TestTags.SET_LOG).performSemanticsAction(SemanticsActions.OnClick)

        assertTrue("the extra set was never written", logged)
    }

    @Test
    fun thePlansTargetRpe_prefillsTheStepper() {
        // ROADMAP N59 reversed: the plan's number is what the stepper opens on, so the lifter reads
        // the plan and changes it when the set felt different rather than starting from a blank field.
        val base = state(isFinished = false)
        setScreen(
            state = base.copy(
                exercises = base.exercises.map {
                    it.copy(suggestion = it.suggestion.copy(targetRpeHalves = 16))
                },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertTextEquals("8")
        composeTestRule.onNodeWithText("Plan: RPE 8").assertExists()
    }

    @Test
    fun withNoPlannedRpe_theStepperStartsAtNine() {
        // A stepper always shows a number, so an exercise with no plan target opens on 9.0, and that
        // is what a logged set records if it is never touched (N59). Nothing captions it: the field
        // already shows what it opens on.
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertTextEquals("9")
        composeTestRule.onNodeWithText("Starts at 9").assertDoesNotExist()
    }

    @Test
    fun aLoggedSet_showsTheRpeItCarries() {
        // N6, N59: effort is part of what a set was, so the row says it on the set's own line rather
        // than leaving it to the small marker a glance can miss.
        val base = state(isFinished = false)
        setScreen(
            state = base.copy(
                exercises = base.exercises.map { row ->
                    row.copy(
                        sets = listOf(
                            SetRow(
                                id = "set1",
                                number = 1,
                                reps = 8,
                                weightGrams = 100_000L,
                                rpeHalves = 19,
                            ),
                        ),
                    )
                },
            ),
        )

        composeTestRule.onNodeWithText("100 kg × 8").assertExists()
        composeTestRule.onNodeWithText("RPE 9.5").assertExists()
    }

    @Test
    fun steppingTheRpe_isWhatTheLoggedSetCarries() {
        // Half-point stepping on the screen (N6): 9.0 → 9.5, and the button beside the stepper
        // writes the value it shows.
        val logged = mutableListOf<SetEdit>()
        setScreen(
            state = state(isFinished = false),
            actions = Actions(onLogSet = { _, edit -> logged += edit }),
        )

        composeTestRule.onNodeWithTag(TestTags.SET_INCREASE_RPE)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithTag(TestTags.SET_RPE_FIELD).assertTextEquals("9.5")
        composeTestRule.onNodeWithTag(TestTags.SET_LOG)
            .performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf(19), logged.map { it.rpeHalves })
    }

    @Test
    fun aRecord_isShownAboveTheWork() {
        setScreen(
            state = state(isFinished = false),
            personalRecord = PersonalRecordMoment(
                exerciseName = "Back Squat",
                reps = 5,
                weightGrams = 100_000L,
                previousBestGrams = 95_000L,
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.PERSONAL_RECORD).assertExists()
        composeTestRule.onNodeWithText("Personal record: 100 kg × 5").assertExists()
        composeTestRule.onNodeWithText("Back Squat — your best before was 95 kg").assertExists()
    }

    @Test
    fun theFirstTimeAtARepCount_saysThatInsteadOfClaimingABest() {
        // There was no bar to clear, and claiming one would be a lie the data does not support.
        setScreen(
            state = state(isFinished = false),
            personalRecord = PersonalRecordMoment(
                exerciseName = "Back Squat",
                reps = 3,
                weightGrams = 60_000L,
                previousBestGrams = null,
            ),
        )

        composeTestRule.onNodeWithText("Back Squat — the first time at this rep count").assertExists()
    }

    @Test
    fun withoutARecord_thereIsNoBanner() {
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.PERSONAL_RECORD).assertDoesNotExist()
    }

    @Test
    fun aHeldDone_isStatedAboveTheWork_andNamesItsReason() {
        // N377: the auto path's silence has to say what it did not write, or it reads as the bug it is not.
        // The reason is the level the lifter chose (N381).
        var dismissed = 0
        setScreen(
            state = state(isFinished = false),
            recoveryHold = RecoveryHoldMoment(
                exerciseName = "Back Squat",
                hold = RecoveryHold.Joint(JointPain(Joint.KNEE, Side.RIGHT, Level.HIGH)),
            ),
            onDismissRecoveryHold = { dismissed++ },
        )

        composeTestRule.onNodeWithTag(TestTags.RECOVERY_HOLD).assertExists()
        composeTestRule.onNodeWithText(
            "Back Squat — Right knee high. No next step was written; the plan is unchanged.",
        ).assertExists()
        composeTestRule.onNodeWithTag(TestTags.RECOVERY_HOLD_DISMISS).performClick()

        assertEquals(1, dismissed)
    }

    @Test
    fun severeJointPain_atTheFinish_offersTheLiftDecision() {
        // N377: the worst level is the plan's question, and its answer is the plan editor's Deload/Replace
        // (N381 puts the line at *very high*).
        var deloaded: RecoveryNotice? = null
        setScreen(
            state = state(isFinished = false),
            recoveryNotice = listOf(
                RecoveryNotice(
                    exerciseName = "Back Squat",
                    templateId = "t1",
                    templateExerciseId = "te-0",
                    exerciseId = "back-squat",
                    pain = JointPain(Joint.KNEE, Side.RIGHT, Level.HIGH),
                ),
            ),
            onDeloadRecovery = { deloaded = it },
        )

        composeTestRule.onNodeWithTag(TestTags.RECOVERY_DIALOG).assertExists()
        composeTestRule.onNodeWithText("Right knee high", substring = true).assertExists()
        composeTestRule.onNodeWithTag(TestTags.recoveryDialogReplace("te-0")).assertExists()
        composeTestRule.onNodeWithTag(TestTags.RECOVERY_DONE).assertExists()
        composeTestRule.onNodeWithTag(TestTags.recoveryDialogDeload("te-0")).performClick()

        assertEquals("te-0", deloaded?.templateExerciseId)
    }

    @Test
    fun editingALoggedSet_opensOnWhatWasStored() {
        // ROADMAP B14: the editor was never told the role or the assistance, so it opened on a
        // plain working set with no help — and saving wrote that over the stored row. A one-rep
        // correction silently destroyed both, which is what this assertion exists to prevent.
        val base = state(isFinished = false)
        setScreen(
            state = base.copy(
                exercises = base.exercises.map { row ->
                    row.copy(
                        sets = listOf(
                            SetRow(
                                id = "set1",
                                number = 1,
                                reps = 8,
                                weightGrams = 0L,
                                setType = SetType.WARMUP,
                                assistanceGrams = 20_000L,
                            ),
                        ),
                    )
                },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.SET_ROW).performClick()

        composeTestRule.onNodeWithText("Role: Warm-up").assertExists()
        composeTestRule.onNodeWithText("-20").assertExists()
    }

    @Test
    fun aGroupedExercise_isLabelledWithItsPlaceInTheSuperset() {
        // ROADMAP B24's gap: N24's label and toggle had no test. Giant-set notation is the only
        // way the screen says two exercises are performed together.
        val base = state(isFinished = false)
        setScreen(
            state = base.copy(
                exercises = base.exercises.map {
                    it.copy(supersetGroup = 1, supersetLabel = "A1")
                },
            ),
        )

        composeTestRule.onNodeWithText("A1 · Back Squat").assertExists()
    }

    @Test
    fun theSupersetTap_isNotDrawnOnTheFirstExercise() {
        // ROADMAP B28: the first exercise has nothing above it to pair with, and drawing the control
        // there was a no-op whose write rewrote every ungrouped row. N53 moved it into the overflow,
        // and the exclusion moves with it: the entry is not offered rather than writing nothing.
        setScreen(state = state(isFinished = false))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()

        composeTestRule.onNodeWithTag(TestTags.supersetToggle("se1")).assertDoesNotExist()
        // The menu itself is still there: the exclusion is the entry, not the whole overflow.
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_REMOVE).assertExists()
    }

    @Test
    fun aFinishedExercise_isNotOfferedTheSupersetTap() {
        // Same rule as its Log set button: a done exercise is out of the round (N7).
        setScreen(state = state(isFinished = true))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()

        composeTestRule.onNodeWithTag(TestTags.supersetToggle("se1")).assertDoesNotExist()
    }

    @Test
    fun aGroupedExercise_isOfferedTheWayOut_ofItsSuperset() {
        // The entry moved into the overflow rather than changing (N53), so the word still follows the
        // state — and finding it here is what proves the menu is where the action went. It is the
        // *second* row: B28 silences the action on the first, which has nothing above it to pair with.
        var toggled: String? = null
        val base = state(isFinished = false)
        setScreen(
            state = base.copy(
                exercises = base.exercises.map { it.copy(supersetGroup = 1, supersetLabel = "A1") } +
                    base.exercises.map {
                        it.copy(id = "se2", name = "Bench Press", supersetGroup = 1, supersetLabel = "A2")
                    },
            ),
            actions = Actions(onToggleSuperset = { toggled = it }),
        )

        // The list is the scrollable: the second row, and its menu with it, is only composed once it
        // is brought into view.
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST)
            .performScrollToNode(hasTestTag(TestTags.exerciseMenu("se2")))
        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se2"))
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithText("Leave the superset").assertExists()
        composeTestRule.onNodeWithTag(TestTags.supersetToggle("se2")).performClick()

        assertEquals("se2", toggled)
    }

    @Test
    fun anExerciseCanBeMovedUpAndDown_fromItsMenu() {
        // ROADMAP N54: the session's own order is editable, and both directions live in the exercise's
        // overflow beside the other rare actions.
        val moved = mutableListOf<Pair<String, Int>>()
        val base = state(isFinished = false)
        setScreen(
            state = base.copy(
                exercises = base.exercises +
                    base.exercises.map { it.copy(id = "se2", name = "Bench Press") },
            ),
            actions = Actions(onMoveExercise = { id, delta -> moved += id to delta }),
        )

        // Each direction is taken from the row that has one: the first moves down, the second moves up.
        // The second row is below the fold, so its menu only exists once the list is scrolled to it.
        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exerciseMove("se1", up = false)).performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST)
            .performScrollToNode(hasTestTag(TestTags.exerciseMenu("se2")))
        // Invoked through the semantics action rather than a tap: the ⋮ of the *second* row lands under
        // the extended FAB after the minimal scroll, and a swallowed tap would read as a missing entry.
        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se2"))
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithTag(TestTags.exerciseMove("se2", up = true)).performClick()

        assertEquals(listOf("se1" to 1, "se2" to -1), moved)
    }

    @Test
    fun aMoveWithNowhereToGo_isNotOffered() {
        // The first row has nothing above it and the last nothing below. An entry that writes nothing
        // is the control B28's row-0 exclusion exists to avoid, so it is not drawn at all (N54).
        val base = state(isFinished = false)
        setScreen(
            state = base.copy(
                exercises = base.exercises +
                    base.exercises.map { it.copy(id = "se2", name = "Bench Press") },
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exerciseMove("se1", up = true)).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.exerciseMove("se1", up = false)).assertExists()
        composeTestRule.onNodeWithTag(TestTags.exerciseMove("se1", up = false)).performClick()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_LIST)
            .performScrollToNode(hasTestTag(TestTags.exerciseMenu("se2")))
        // Invoked through the semantics action rather than a tap: the ⋮ of the *second* row lands under
        // the extended FAB after the minimal scroll, and a swallowed tap would read as a missing entry.
        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se2"))
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithTag(TestTags.exerciseMove("se2", up = false)).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.exerciseMove("se2", up = true)).assertExists()
    }

    @Test
    fun pastTheLastPlannedSet_theControlSaysTheNextOneIsExtra() {
        // ROADMAP N52: the plan is the template the workout was started from, so the moment its last
        // set is written is the moment the app can say the planned work is done — rather than only in
        // the review, after Finish. N70 kept the same line for exactly that state.
        setScreen(state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 3, planned = 3))))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_DONE).assertExists()
        composeTestRule.onNodeWithText("Planned work done — log extra sets if you want them.")
            .assertExists()
        composeTestRule.onNodeWithText("Log extra set").assertExists()
        // The label no longer promises the plan's next set, because the plan does not name one: it
        // drops back to the plain label rather than naming the last planned one again.
        composeTestRule.onNodeWithText("Log set").assertDoesNotExist()
    }

    @Test
    fun withAPlannedSetStillToWrite_theLineStatesWhichSetThisIs() {
        // N400: the notice states the place rather than the remainder. "How many are left" is derivable
        // from it; "where am I" was not, and it is what tells a ramp from a straight run.
        setScreen(state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 2, planned = 3))))

        // The notice answers to its own tag: one tag cannot mean "the plan is done" and "there is still
        // work to write" at once (N70).
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_LEFT).assertExists()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_DONE).assertDoesNotExist()
        composeTestRule.onNodeWithText("Set 3 of 3").assertExists()
        composeTestRule.onNodeWithText("Log set").assertExists()
    }

    @Test
    fun thePlace_isTheSetAboutToBeWritten() {
        setScreen(state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 1, planned = 3))))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_LEFT).assertExists()
        composeTestRule.onNodeWithText("Set 2 of 3").assertExists()
    }

    @Test
    fun theExerciseTaxonomy_andSetsLeftNotice_readAtBodyMedium() {
        // N390 raises these lines so they can be read mid-set. Their text is unchanged, so the size is
        // what the test has to read back — asserting the string alone would pass on the old bodySmall.
        setScreen(state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 1, planned = 3))))

        assertEquals(
            Typography.bodyMedium.fontSize,
            textLayout("Quads · Barbell").layoutInput.style.fontSize,
        )
        assertEquals(
            Typography.bodyMedium.fontSize,
            textLayout("Set 2 of 3").layoutInput.style.fontSize,
        )
    }

    @Test
    fun theExerciseHeaderAndNotice_layOutAtTheLargestFontScale() {
        // N390's screen check: the lines it raised are read mid-set, so the screen must still compose
        // and keep both of them on it at Android's largest font scale. Robolectric's legacy text
        // metrics give every glyph a one-pixel advance, so a text-overflow flag would fire on every
        // string here; what the test can state is that the laid-out screen still shows both lines.
        setScreen(
            state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 1, planned = 3))),
            fontScale = LARGEST_FONT_SCALE,
        )

        composeTestRule.onNodeWithText("Back Squat").assertIsDisplayed()
        val notice = composeTestRule.onNodeWithText("Set 2 of 3")
        notice.assertIsDisplayed()
        val root = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue(
            "the notice stays inside the screen",
            notice.fetchSemanticsNode().boundsInRoot.bottom <= root.bottom,
        )
    }

    @Test
    fun aPendingRung_statesTheRunBeforeItsFirstSetIsWritten() {
        // N401: the ladder is stated while its first rung is in front of the lifter. The decision the line
        // informs is whether to start the run at all, so one rung at a time is one set too late.
        val row = plannedRow(logged = 1, planned = 3).copy(
            suggestion = SetSuggestion(
                reps = 5,
                weightGrams = 80_000,
                setType = SetType.DROP,
                run = RungPreview(
                    role = SetType.DROP,
                    loads = listOf(Load(80_000, 0), Load(60_000, 0)),
                    anchor = Load(100_000, 0),
                ),
            ),
        )

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithTag(TestTags.exerciseRunPreview("se1")).assertExists()
        composeTestRule.onNodeWithText("Drop · 2 rungs left · 80 kg, 60 kg · from your 100 kg").assertExists()
    }

    @Test
    fun theSetAfterThisOne_isStatedWithItsRoleAndNumbers() {
        // N407: a plan whose fourth place is a drop said nothing about it while the lifter was on the
        // anchor. The next place is now its own line — the role and the numbers the plan gives it: a drop's
        // load comes off its anchor's target until the bar is lifted (N79), and a rung states the reps on
        // screen because the plan names none (N79). The place line stays the one N400 wrote.
        val row = plannedRow(logged = 2, planned = 4).copy(
            suggestion = SetSuggestion(reps = 5, weightGrams = 100_000),
            nextPlace = PlanSheetRow(
                place = 4,
                position = 4,
                role = SetType.DROP,
                target = PlannedTarget(reps = null, weightGrams = 80_000, role = SetType.DROP),
            ),
        )

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithText("Set 3 of 4").assertExists()
        composeTestRule.onNodeWithTag(TestTags.exerciseNextPlace("se1")).assertExists()
        composeTestRule.onNodeWithText("Next · Drop · 5 × 80 kg").assertExists()
    }

    @Test
    fun aTimedMovementsNextPlace_statesTheHoldNotARepCount() {
        // N407, N220: a held movement has no reps to inherit from the set above; the value that carries
        // is the duration the fields open on.
        val row = plannedRow(logged = 1, planned = 3).copy(
            isTimed = true,
            suggestion = SetSuggestion(reps = 0, weightGrams = 80_000, durationSeconds = 45),
            nextPlace = PlanSheetRow(
                place = 2,
                position = 2,
                role = SetType.DROP,
                target = PlannedTarget(reps = null, weightGrams = 60_000, role = SetType.DROP),
            ),
        )

        setScreen(state(isFinished = false, isTimed = true).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithText("Next · Drop · 0:45 · 60 kg").assertExists()
    }

    @Test
    fun theLastPlannedSet_statesNothingAfterIt() {
        // No next place, no line: the header does not describe a set the plan does not name.
        val row = plannedRow(logged = 2, planned = 3).copy(
            suggestion = SetSuggestion(reps = 5, weightGrams = 100_000),
        )

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithTag(TestTags.exerciseNextPlace("se1")).assertDoesNotExist()
    }

    @Test
    fun thePlanEntry_opensTheReadOnlySheet() {
        // N402: the places still to come are a look, not an editor. The entry lives in the exercise's own
        // overflow because N53 keeps the header to what is read constantly mid-session.
        val row = plannedRow(logged = 1, planned = 3).copy(
            suggestion = SetSuggestion(reps = 8, weightGrams = 80_000),
            planRpeHalves = 16,
            planRows = listOf(
                PlanSheetRow(
                    place = 2,
                    position = 2,
                    role = SetType.NORMAL,
                    target = PlannedTarget(reps = 8, weightGrams = 80_000),
                ),
                PlanSheetRow(
                    place = 3,
                    position = 3,
                    role = SetType.DROP,
                    target = PlannedTarget(reps = null, weightGrams = null, role = SetType.DROP),
                ),
            ),
        )

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exercisePlan("se1")).performClick()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_SHEET).assertExists()
        composeTestRule.onNodeWithTag(TestTags.exercisePlanRow("se1", 2)).assertExists()
        composeTestRule.onNodeWithText("Target RPE 8").assertExists()
        composeTestRule.onNodeWithText("2. Working · 8 × 80 kg").assertExists()
        // A rung before its anchor is lifted names what it takes off rather than a number (N79, N402).
        composeTestRule.onNodeWithText("3. Drop · load from the set above").assertExists()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_SHEET_CLOSE).performClick()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_SHEET).assertDoesNotExist()
    }

    @Test
    fun theSheetsTargetRpe_isTheExercises_evenWhileARungIsQueued() {
        // N59, N79: the target effort belongs to the exercise, not to the pending set. A rung carries no
        // rating of its own, so reading the line off the prefill dropped it exactly when a run was in front
        // of the lifter — which is when the sheet is worth the most.
        val row = plannedRow(logged = 1, planned = 3).copy(
            suggestion = SetSuggestion(reps = 5, weightGrams = 60_000, setType = SetType.DROP),
            planRpeHalves = 16,
            planRows = listOf(
                PlanSheetRow(
                    place = 3,
                    position = 3,
                    role = SetType.DROP,
                    target = PlannedTarget(reps = null, weightGrams = 60_000, role = SetType.DROP),
                ),
            ),
        )

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exercisePlan("se1")).performClick()

        composeTestRule.onNodeWithText("Target RPE 8").assertExists()
    }

    @Test
    fun theSheetStatesAnAssistedLoad_andAWeightedHold_asTheirFieldsDo() {
        // N15, B153, N376: the sheet's row is the numbers the fields will hold. An assisted movement's load
        // is the help it states ("-20 kg"), never a 0 kg beside it, and a weighted hold states its time and
        // its load — the row must not print the weight half alone.
        val row = plannedRow(logged = 0, planned = 2).copy(
            planRows = listOf(
                PlanSheetRow(
                    place = 1,
                    position = 1,
                    role = SetType.NORMAL,
                    target = PlannedTarget(reps = 8, weightGrams = 0, assistanceGrams = 20_000),
                ),
                PlanSheetRow(
                    place = 2,
                    position = 2,
                    role = SetType.NORMAL,
                    target = PlannedTarget(reps = null, weightGrams = 40_000, durationSeconds = 45),
                ),
            ),
        )

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exercisePlan("se1")).performClick()

        composeTestRule.onNodeWithText("1. Working · 8 × -20 kg").assertExists()
        composeTestRule.onNodeWithText("2. Working · 0:45 · 40 kg").assertExists()
    }

    @Test
    fun aMovementWithNothingLeftInThePlan_offersNoPlanEntry() {
        val row = plannedRow(logged = 3, planned = 3)

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exercisePlan("se1")).assertDoesNotExist()
    }

    @Test
    fun theSheetNumbersTheSetsThatStandOnTheirOwn() {
        // N112, N400: a warm-up takes no number, and the numbered rows are the places the line above the fields
        // speaks in — two series would have the sheet call the first working set "2" while the notice calls it
        // "Set 1 of 2". The tag stays the row's own position, so a warm-up is addressable.
        val row = plannedRow(logged = 0, planned = 2).copy(
            planRows = listOf(
                PlanSheetRow(
                    place = null,
                    position = 1,
                    role = SetType.WARMUP,
                    target = PlannedTarget(reps = 8, weightGrams = 40_000, role = SetType.WARMUP),
                ),
                PlanSheetRow(
                    place = 1,
                    position = 2,
                    role = SetType.NORMAL,
                    target = PlannedTarget(reps = 8, weightGrams = 80_000),
                ),
            ),
        )

        setScreen(state(isFinished = false).copy(exercises = listOf(row)))

        composeTestRule.onNodeWithTag(TestTags.exerciseMenu("se1")).performClick()
        composeTestRule.onNodeWithTag(TestTags.exercisePlan("se1")).performClick()

        composeTestRule.onNodeWithText("Warm-up · 8 × 40 kg").assertExists()
        composeTestRule.onNodeWithText("1. Working · 8 × 80 kg").assertExists()
        composeTestRule.onNodeWithTag(TestTags.exercisePlanRow("se1", 1)).assertExists()
        composeTestRule.onNodeWithTag(TestTags.exercisePlanRow("se1", 2)).assertExists()
    }

    @Test
    fun aStraightSet_statesNoRun() {
        // The line exists only on a rung: a working set has no group to describe, and a line that said so
        // would be chrome on every exercise.
        setScreen(state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 1, planned = 3))))

        composeTestRule.onNodeWithTag(TestTags.exerciseRunPreview("se1")).assertDoesNotExist()
    }

    @Test
    fun anExerciseWithNoPlan_isNeverCalledDone() {
        // An empty workout's exercise has no plan behind it, so there is no work to have finished —
        // and a null count is not zero.
        setScreen(state(isFinished = false).copy(exercises = listOf(plannedRow(logged = 9, planned = null))))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_DONE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_PLAN_LEFT).assertDoesNotExist()
        composeTestRule.onNodeWithText("Log set").assertExists()
    }

    /** One exercise with a plan behind it and [logged] sets already written. */
    private fun plannedRow(logged: Int, planned: Int?): SessionExerciseRow = SessionExerciseRow(
        id = "se1",
        exerciseId = "back-squat",
        name = "Back Squat",
        subtitle = "Quads · Barbell",
        plannedSetCount = planned,
        sets = List(logged) { index ->
            SetRow(id = "set$index", number = index + 1, reps = 5, weightGrams = 100_000)
        },
        suggestion = SetSuggestion(reps = 5, weightGrams = 100_000),
    )

    /**
     * The layout a text node actually produced (N390).
     *
     * Compose exposes it through a semantics action, which is the only way a test can read the style the
     * screen chose and whether the text was clipped — the string alone says neither.
     */
    private fun textLayout(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        composeTestRule.onNodeWithText(text, useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult]
            .action
            ?.invoke(results)
        return results.single()
    }

    private companion object {
        /** Android's largest font scale (N390), the top of the range the screen check runs at. */
        const val LARGEST_FONT_SCALE = 2f
    }
}
