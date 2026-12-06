package com.example.androidapp.ui.workout

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionMiss
import com.example.androidapp.domain.model.ProgressionPerformance
import com.example.androidapp.domain.model.ProgressionPlanSet
import com.example.androidapp.domain.model.ProgressionSetPrompt
import com.example.androidapp.domain.model.ProgressionTargets
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.theme.AndroidAppTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The note auto progression reads back, with its edit entry (ROADMAP N299, N389, N395, N396).
 *
 * The app wrote without being asked, so the note states every prescribed set's outcome and offers the plan
 * editor. The action and the rows are asserted through their controls and text rather than by reading the
 * moment back.
 */
@RunWith(AndroidJUnit4::class)
class AutoProgressionNoteTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** One moved set: the direction and the before → after the note reads (N373). */
    private fun moved(
        number: Int,
        direction: ProgressionDirection,
        before: ProgressionTargets,
        after: ProgressionTargets,
    ) = AutoProgressionSet(
        number = number,
        outcome = AutoProgressionOutcome.Moved(
            AutoProgressionStep(
                direction = direction,
                before = before,
                after = after,
                number = number,
            ),
        ),
    )

    /** One set the rule left alone, with the numbers its reason is measured from (N395). */
    private fun unchanged(
        number: Int,
        miss: ProgressionMiss,
        targetReps: Int = 5,
        performedReps: Int = 3,
    ): AutoProgressionSet {
        val prompt = ProgressionSetPrompt(
            planned = ProgressionPlanSet(
                setId = "s$number",
                setIndex = number,
                targetRepsMax = targetReps,
                targetRpeHalves = 16,
            ),
            performed = ProgressionPerformance(reps = performedReps, weightGrams = 100_000L, rpeHalves = 16),
            miss = miss,
        )
        return AutoProgressionSet(number = number, outcome = AutoProgressionOutcome.Unchanged(prompt, miss))
    }

    /** A set the batch chose but did not write (B472, N395). */
    private fun notWritten(number: Int) =
        AutoProgressionSet(number = number, outcome = AutoProgressionOutcome.NotWritten)

    private fun note(
        sets: List<AutoProgressionSet>,
        sharedMiss: ProgressionSetPrompt? = null,
        stallRun: Int = 0,
        onEdit: () -> Unit = {},
        onDismiss: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            AndroidAppTheme {
                AutoProgressionNote(
                    moment = AutoProgressionMoment(
                        sessionExerciseId = "se1",
                        unit = WeightUnit.KILOGRAMS,
                        sets = sets,
                        sharedMiss = sharedMiss,
                        stallRun = stallRun,
                    ),
                    onEdit = onEdit,
                    onDismiss = onDismiss,
                )
            }
        }
    }

    @Test
    fun aBatchOfTwoSteps_statesEachSetAndItsMove() {
        // N373: a batch states what each set left, not only how many were touched.
        note(
            sets = listOf(
                moved(
                    1,
                    ProgressionDirection.REPS,
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 5),
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                ),
                moved(
                    2,
                    ProgressionDirection.REPS,
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 7),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Set 1 · 5 → 6 reps").assertExists()
        composeTestRule.onNodeWithText("Set 2 · 6 → 7 reps").assertExists()
    }

    @Test
    fun aHoldStep_statesItsSeconds() {
        // N373: the seconds branch is the one direction a hold earns, and it must read as time rather than as
        // a weight or a rep count.
        note(
            sets = listOf(
                moved(
                    1,
                    ProgressionDirection.SECONDS,
                    ProgressionTargets(durationSeconds = 45),
                    ProgressionTargets(durationSeconds = 60),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Set 1 · 0:45 → 1:00").assertExists()
    }

    @Test
    fun everyPrescribedSet_hasARow() {
        // N395: the note used to list only the moved sets, so a plan's unchanged sets had no line. A moved
        // set keeps its before → after, an unchanged one states the reason the rule measured, and the third
        // is at its ceiling with nowhere to go.
        note(
            sets = listOf(
                moved(
                    1,
                    ProgressionDirection.LOAD,
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 8),
                    ProgressionTargets(weightGrams = 102_500L, repsCurrent = 5),
                ),
                unchanged(2, ProgressionMiss.REPS_SHORT),
                unchanged(3, ProgressionMiss.TOPPED_OUT, targetReps = 5, performedReps = 5),
            ),
        )

        composeTestRule.onNodeWithText("Set 1 · 100 kg → 102.5 kg").assertExists()
        composeTestRule.onNodeWithText("Set 2 · no change · 2 reps short of the plan").assertExists()
        composeTestRule
            .onNodeWithText("Set 3 · no change · At the top of 5 reps, with no weight to raise")
            .assertExists()
    }

    @Test
    fun aSharedReason_isStatedOnce_aboveTheRows() {
        // N226: two rows saying the same measured shortfall are one fact, so the reason moves above them and
        // each row keeps only "no change" (N395).
        val first = unchanged(1, ProgressionMiss.REPS_SHORT)
        val second = unchanged(2, ProgressionMiss.REPS_SHORT)
        val shared = (first.outcome as AutoProgressionOutcome.Unchanged).prompt
        note(sets = listOf(first, second), sharedMiss = shared)

        composeTestRule.onNodeWithText("2 reps short of the plan").assertExists()
        composeTestRule.onNodeWithText("Set 1 · no change").assertExists()
        composeTestRule.onNodeWithText("Set 2 · no change").assertExists()
    }

    @Test
    fun aPartialBatch_statesTheSetTheWriteMissed() {
        // B472/N395: what landed is shown before a later failure is said. A set the batch did not reach is
        // not "no change" — the rule may well have judged it — so it states that the write did not reach it.
        note(
            sets = listOf(
                moved(
                    1,
                    ProgressionDirection.REPS,
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 5),
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                ),
                notWritten(2),
            ),
        )

        composeTestRule.onNodeWithText("Set 1 · 5 → 6 reps").assertExists()
        composeTestRule.onNodeWithText("Set 2 · not written").assertExists()
    }

    @Test
    fun edit_opensThePlan() {
        var edited = false
        note(
            sets = listOf(
                moved(
                    1,
                    ProgressionDirection.REPS,
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 5),
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                ),
            ),
            onEdit = { edited = true },
        )

        composeTestRule.onNodeWithText("Edit plan").assertExists()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_EDIT).assertExists()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_EDIT).performClick()

        assertThat(edited).isTrue()
    }

    @Test
    fun aStallRun_isNamedBeforeTheThreshold() {
        // N392: the Done that wrote nothing is the one a run grows on, so the note has to speak for it. Its
        // sets still carry the reasons the rule gave (N395).
        note(sets = listOf(unchanged(1, ProgressionMiss.REPS_SHORT)), stallRun = 2)

        composeTestRule.onNodeWithText("No step was written").assertExists()
        composeTestRule.onNodeWithText("Stall 2 of 3").assertExists()
        composeTestRule.onNodeWithText("Set 1 · no change · 2 reps short of the plan").assertExists()
        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_EDIT).assertDoesNotExist()
    }

    @Test
    fun aRunAtTheThreshold_saysStalled() {
        note(sets = listOf(unchanged(1, ProgressionMiss.REPS_SHORT)), stallRun = 3)

        composeTestRule.onNodeWithText("Stalled").assertExists()
    }

    @Test
    fun dismissHidesTheNoteWithoutUndoingTheStep() {
        var dismissed = false
        note(
            sets = listOf(
                moved(
                    1,
                    ProgressionDirection.REPS,
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 5),
                    ProgressionTargets(weightGrams = 100_000L, repsCurrent = 6),
                ),
            ),
            onDismiss = { dismissed = true },
        )

        composeTestRule.onNodeWithTag(TestTags.AUTO_PROGRESSION_DISMISS).performClick()

        assertThat(dismissed).isTrue()
    }
}
