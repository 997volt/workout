package com.example.androidapp.ui.workout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionTargets
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.theme.AndroidAppTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The note auto progression reads back with its undo (ROADMAP N299, N389).
 *
 * The app wrote without being asked, so the one thing the note must offer is the way back. Both
 * actions are asserted through their controls rather than by reading the moment back.
 */
@RunWith(AndroidJUnit4::class)
class AutoProgressionNoteTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun theNoteSaysTheNextTarget_andUndoAsksFirst() {
        var undone = false
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        steps = listOf(
                            AutoProgressionStep(
                                writeId = "w1",
                                direction = ProgressionDirection.LOAD,
                                before = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 8),
                                after = ProgressionTargets(weightGrams = 102_500L, repsCurrent = 5),
                                number = 1,
                            ),
                        ),
                    ),
                    exerciseName = "Bench Press",
                    onUndo = { undone = true },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION).assertIsDisplayed()
        composeTestRule.onNodeWithText("Set 1 · 100 kg → 102.5 kg").assertExists()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO).performClick()

        assertThat(undone).isFalse()
        composeTestRule.onNodeWithText("Take back these changes?").assertExists()
        composeTestRule
            .onNodeWithText("Restore the plan for Bench Press to what it was before this batch?")
            .assertExists()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO_CONFIRM).performClick()

        assertThat(undone).isTrue()
    }

    @Test
    fun cancellingTheUndo_leavesTheBatchAndTheWayBack() {
        var undone = false
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        steps = listOf(
                            AutoProgressionStep(
                                writeId = "w1",
                                direction = ProgressionDirection.REPS,
                                before = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 5),
                                after = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                                number = 1,
                            ),
                        ),
                    ),
                    exerciseName = "Bench Press",
                    onUndo = { undone = true },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO).performClick()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO_CANCEL).performClick()

        assertThat(undone).isFalse()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO).assertExists()
    }

    @Test
    fun aBatchOfTwoSteps_statesEachSetAndItsMove() {
        // N373: a batch states what each set left, not only how many were touched.
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        steps = listOf(
                            AutoProgressionStep(
                                writeId = "w1",
                                direction = ProgressionDirection.REPS,
                                before = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 5),
                                after = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                                number = 1,
                            ),
                            AutoProgressionStep(
                                writeId = "w2",
                                direction = ProgressionDirection.REPS,
                                before = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                                after = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 7),
                                number = 2,
                            ),
                        ),
                    ),
                    exerciseName = "Bench Press",
                    onUndo = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Set 1 · 5 → 6 reps").assertExists()
        composeTestRule.onNodeWithText("Set 2 · 6 → 7 reps").assertExists()
    }

    @Test
    fun aHoldStep_statesItsSeconds() {
        // N373: the seconds branch is the one direction a hold earns, and it must read as time rather than as
        // a weight or a rep count.
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        steps = listOf(
                            AutoProgressionStep(
                                writeId = "w1",
                                direction = ProgressionDirection.SECONDS,
                                before = ProgressionTargets(durationSeconds = 45),
                                after = ProgressionTargets(durationSeconds = 60),
                                number = 1,
                            ),
                        ),
                    ),
                    exerciseName = "Bench Press",
                    onUndo = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Set 1 · 0:45 → 1:00").assertExists()
    }

    @Test
    fun aStallRun_isNamedBeforeTheThreshold() {
        // N392: the Done that wrote nothing is the one a run grows on, so the note has to speak for it.
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        steps = emptyList(),
                        stallRun = 2,
                    ),
                    exerciseName = "Bench Press",
                    onUndo = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText("No step was written").assertExists()
        composeTestRule.onNodeWithText("Stall 2 of 3").assertExists()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO).assertDoesNotExist()
    }

    @Test
    fun aRunAtTheThreshold_saysStalled() {
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        steps = emptyList(),
                        stallRun = 3,
                    ),
                    exerciseName = "Bench Press",
                    onUndo = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Stalled").assertExists()
    }

    @Test
    fun dismissHidesTheNoteWithoutUndoingTheStep() {
        var dismissed = false
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        steps = listOf(
                            AutoProgressionStep(
                                writeId = "w1",
                                direction = ProgressionDirection.REPS,
                                before = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 5),
                                after = ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                                number = 1,
                            ),
                        ),
                    ),
                    exerciseName = "Bench Press",
                    onUndo = {},
                    onDismiss = { dismissed = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_DISMISS).performClick()

        assertThat(dismissed).isTrue()
    }

    @Test
    fun aLongBatch_scrollsInTheConfirmation() {
        // N393: the confirmation lists the whole batch, so a plan with many sets must scroll the body
        // rather than clip the last write the lifter is deciding about.
        val steps = (1..20).map { number ->
            AutoProgressionStep(
                writeId = "w$number",
                direction = ProgressionDirection.REPS,
                before = ProgressionTargets(weightGrams = 100_000L, repsCurrent = number),
                after = ProgressionTargets(weightGrams = 100_000L, repsCurrent = number + 1),
                number = number,
            )
        }
        composeTestRule.setContent {
            AndroidAppTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AutoProgressionNote(
                        moment = AutoProgressionMoment(
                            sessionExerciseId = "se1",
                            unit = WeightUnit.KILOGRAMS,
                            steps = steps,
                        ),
                        exerciseName = "Bench Press",
                        onUndo = {},
                        onDismiss = {},
                    )
                }
            }
        }

        // A batch this long pushes the note's own Undo below the fold; the outer scroll reaches it.
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO)
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_UNDO_BATCH, useUnmergedTree = true)
            .assert(hasScrollAction())
    }
}
