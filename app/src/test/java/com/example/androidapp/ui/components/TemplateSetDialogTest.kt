package com.example.androidapp.ui.components

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.repository.TemplateSetEdit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The planned-set dialog (ROADMAP N14).
 *
 * The first test is the one that matters: the draft used to be a plain `remember` because a data class is not
 * Bundle-saveable, and registering one threw as the dialog opened. B376 gave it a saver; the rotation test
 * below is the guard that the old crash cannot come back.
 */
@RunWith(AndroidJUnit4::class)
class TemplateSetDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var saved: TemplateSetEdit? = null

    private fun show(
        initial: TemplateSetEdit = TemplateSetEdit(),
        isNew: Boolean = true,
        stepGrams: Long? = null,
        /** Whether this row opens its run, which is where a run's value is written (N79, B120). */
        holdsTheRunValue: Boolean = true,
    ) {
        composeTestRule.setContent {
            TemplateSetDialog(
                initial = initial,
                isNew = isNew,
                onDismiss = {},
                onSave = { saved = it },
                stepGrams = stepGrams,
                holdsTheRunValue = holdsTheRunValue,
            )
        }
    }

    @Test
    fun thePlanRolePicker_doesNotOfferAFailedAttempt() {
        // N329: a plan prescribes work; a failed attempt is performed, never planned. The tag is the
        // template dialog's own — `setRole` names the session dialog's option, so asserting on it here
        // tested nothing (N334).
        show()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_ROLE).performClick()

        composeTestRule.onNodeWithTag(TestTags.templateSetRole(SetType.FAILED_ATTEMPT.name))
            .assertDoesNotExist()
    }

    @Test
    fun aRotation_keepsThePlannedDraft() {
        // B376: the host's open id is saveable, so the dialog is still on screen after a configuration
        // change; its draft has to be there with it.
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent {
            TemplateSetDialog(
                initial = TemplateSetEdit(),
                isNew = true,
                onDismiss = {},
                onSave = { saved = it },
                saveKey = "new",
            )
        }

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN)
            .performScrollTo()
            .performTextInput("7")
        tester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN)
            .performScrollTo()
            .assertTextContains("7")
    }

    @Test
    fun aPlanCanPrescribeAHold_andRefusesBothHalves() {
        // ROADMAP N242: a plan's set names reps or a hold, never both — the exclusivity the performed set's
        // write boundary already refuses, asked here before the tap.
        val initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 5)
        show(initial = initial)

        // The hold field is offered beside the range, and the ± pair steps it by 15 seconds. It sits at the
        // foot of a scrolling column, so reaching it is a scroll — the same way a lifter reaches it.
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_HOLD).performScrollTo()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_HOLD).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_HOLD).assertTextContains("0:30")

        // With a rep target still in the range the row is refused rather than half-written.
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).assertIsNotEnabled()

        // Clearing the range makes it a hold, and the save carries the seconds.
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN).performScrollTo().performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MAX).performScrollTo().performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DECREASE_HOLD).assertExists()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals("one tap of the hold step, in seconds", 30, saved?.targetDurationSeconds)
        assertEquals(null, saved?.targetRepsMin)
    }

    @Test
    fun theDialogOpens_andSavesWhatWasTyped() {
        show()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_WEIGHT).performTextInput("140")
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN).performTextInput("1")
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MAX).performTextInput("2")
        // The ± pairs gave every number a row of its own (N111), so the note is scrolled to: a node
        // below Robolectric's window takes no text.
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_NOTE).performScrollTo().performTextInput("grind")
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(140_000L, saved?.targetWeightGrams)
        assertEquals(1, saved?.targetRepsMin)
        assertEquals(2, saved?.targetRepsMax)
        assertEquals("grind", saved?.note)
    }

    @Test
    fun everyFieldCanBeLeftEmpty() {
        // A plan may say "work up to a heavy single" and mean it (N14).
        show()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(TemplateSetEdit(role = SetType.NORMAL), saved)
    }

    @Test
    fun theRoleCanBeChanged_fromTheDialog() {
        show()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_ROLE).performClick()
        composeTestRule.onNodeWithTag(TestTags.templateSetRole("TOP_SET")).performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(SetType.TOP_SET, saved?.role)
    }

    @Test
    fun anExistingTargets_areShownRatherThanReset() {
        show(
            initial = TemplateSetEdit(
                role = SetType.TOP_SET,
                targetWeightGrams = 60_000L,
                targetRepsMax = 8,
            ),
            isNew = false,
        )

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(SetType.TOP_SET, saved?.role)
        assertEquals(60_000L, saved?.targetWeightGrams)
        assertEquals(8, saved?.targetRepsMax)
    }

    @Test
    fun aDropsValue_isShown_andIsWhatTheSaveCarries() {
        // ROADMAP N79: a drop rung is authored by the value it takes off the anchor, so that is what
        // the dialog opens on and what a save without edits writes back — a rung carries no weight or
        // reps of its own for this test to have been about.
        show(
            initial = TemplateSetEdit(role = SetType.DROP, dropValueGrams = 20_000L),
            isNew = false,
        )

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DROP_VALUE)
            .assertTextContains("20", substring = true)
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(SetType.DROP, saved?.role)
        assertEquals(20_000L, saved?.dropValueGrams)
        assertNull("and nothing it does not have", saved?.targetWeightGrams)
    }

    @Test
    fun steppingTheLoad_movesByTheUnitsStep() {
        // ROADMAP N111: a target is stated the way a logged set is. With no step of its own this
        // exercise moves by the unit's, which is the 2.5 kg a pair of plates gives.
        show(initial = TemplateSetEdit(targetWeightGrams = 100_000L), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_WEIGHT).performClick()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_WEIGHT).assertTextContains("102.5")
    }

    @Test
    fun steppingTheLoad_usesTheExercisesOwnStep() {
        // N77 reaches the plan too: a machine that jumps 5 kg is authored in 5 kg, not in the unit's.
        show(
            initial = TemplateSetEdit(targetWeightGrams = 100_000L),
            isNew = false,
            stepGrams = 5_000L,
        )

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_WEIGHT).performClick()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_WEIGHT).assertTextContains("105")
    }

    @Test
    fun steppingATargetDown_pastZero_becomesAssistance() {
        // One signed field, exactly as a logged set's is (N15, N111): 1 kg down once is 1 − 2.5, and a
        // negative weight is still impossible — it is the machine's help instead, which the save
        // writes to its own column.
        show(initial = TemplateSetEdit(targetWeightGrams = 1_000L), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DECREASE_WEIGHT).performClick()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_WEIGHT).assertTextContains("-1.5")

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(0L, saved?.targetWeightGrams)
        assertEquals(1_500L, saved?.targetAssistanceGrams)
    }

    @Test
    fun theRepsRange_stepsEachEndOnItsOwn() {
        // N111: a plan writes a range where a logged set is one number, so each end keeps its own pair.
        show(initial = TemplateSetEdit(targetRepsMin = 8, targetRepsMax = 10), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_REPS_MIN).performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_REPS_MAX).performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_REPS_MAX).performClick()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN).assertTextContains("9")
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MAX).assertTextContains("12")
    }

    @Test
    fun steppingRepsDown_stopsAtOne() {
        // The workout's floor, on the plan's fields: a set of zero reps is not a set.
        show(initial = TemplateSetEdit(targetRepsMin = 1), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DECREASE_REPS_MIN).performClick()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN).assertTextContains("1")
    }

    @Test
    fun theRepsTarget_opensOnTheClimb() {
        // N409: the report — after auto progression the prescribed count for the next session could not
        // be edited: the dialog showed the range's two ends and the target was the app's alone. It opens
        // on the climb now.
        show(
            initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 8, targetRepsCurrent = 6),
            isNew = false,
        )

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_TARGET)
            .assertTextContains("6", substring = true)
    }

    @Test
    fun editingTheRepsTarget_isWhatTheSaveCarries() {
        // N409: the count the next session prescribes is the lifter's to set — and the range's ends are
        // not what moved.
        show(
            initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 8, targetRepsCurrent = 6),
            isNew = false,
        )

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_REPS_TARGET)
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(7, saved?.targetRepsCurrent)
        assertEquals(5, saved?.targetRepsMin)
        assertEquals(8, saved?.targetRepsMax)
    }

    @Test
    fun theRepsTarget_stepsDownOnItsOwnPair() {
        // N409: the target has its own ± pair, one rep a tap, like the range's ends (N111).
        show(
            initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 8, targetRepsCurrent = 7),
            isNew = false,
        )

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DECREASE_REPS_TARGET)
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(6, saved?.targetRepsCurrent)
    }

    @Test
    fun aRepsTargetOutsideTheRange_isRefused() {
        // N409: a target is a place in the range. A number outside it is refused rather than clamped into
        // one the lifter did not type.
        show(initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 8), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_TARGET)
            .performScrollTo()
            .performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_TARGET).performTextInput("9")

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).assertIsNotEnabled()
    }

    @Test
    fun aSetWithNoReps_hasNoRepsTarget() {
        // N409: a target is a place in a range; a set that names no reps has no place to stand in.
        show(initial = TemplateSetEdit(targetWeightGrams = 60_000L), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_TARGET).assertDoesNotExist()
    }

    @Test
    fun anUnmovedRange_keepsNoStoredTarget() {
        // N74, N409: a set auto progression has never moved carries no current target — the field shows
        // the floor, but saving without touching the target must not materialize a number the plan never
        // had.
        show(initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 8), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(5, saved?.targetRepsMin)
        assertEquals(8, saved?.targetRepsMax)
        assertNull(saved?.targetRepsCurrent)
    }

    @Test
    fun aLoweredFloor_movesAnUnstatedTargetWithIt() {
        // N409: the field shows the fallback, not a target the plan holds. Widening the range must not
        // materialize the old floor as the new target.
        show(initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 8), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN)
            .performScrollTo()
            .performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN).performTextInput("3")
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(3, saved?.targetRepsMin)
        assertEquals(8, saved?.targetRepsMax)
        assertNull("the old floor is not a stored target", saved?.targetRepsCurrent)
    }

    @Test
    fun aRaisedFloor_leavesTheUnstatedTargetInsideTheRange() {
        // N409: the fallback follows the range, so raising the floor does not leave the field on the old
        // value and disable an ordinary range edit.
        show(initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 8), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN)
            .performScrollTo()
            .performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MIN).performTextInput("6")

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_TARGET)
            .performScrollTo()
            .assertTextContains("6", substring = true)
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).assertIsEnabled().performClick()

        assertEquals(6, saved?.targetRepsMin)
        assertNull(saved?.targetRepsCurrent)
    }

    @Test
    fun changingAMaxOnlyRange_doesNotStoreTheOldCeiling() {
        // N409: with no floor to fall back on, the ceiling is the fallback — and it must move with the
        // range rather than becoming a stored target when the ceiling is widened.
        show(initial = TemplateSetEdit(targetRepsMax = 8), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MAX)
            .performScrollTo()
            .performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_REPS_MAX).performTextInput("10")
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(10, saved?.targetRepsMax)
        assertNull("the old ceiling is not a stored target", saved?.targetRepsCurrent)
    }

    @Test
    fun aRangeSteppedBackwards_isRefused_ratherThanSwapped() {
        // The two ends do not police each other (N111): a max stepped under the min is the invalid
        // state typing it already was, and the save is what refuses it — swapping the ends here would
        // silently change what the lifter asked for.
        show(initial = TemplateSetEdit(targetRepsMin = 5, targetRepsMax = 5), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DECREASE_REPS_MAX).performClick()

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).assertIsNotEnabled()
    }

    @Test
    fun steppingTheDropValue_movesByTheSameStep() {
        // A run's value is a load, so it moves like one (N111) — both ways, and the restore is what
        // says the two buttons step the same amount.
        show(initial = TemplateSetEdit(role = SetType.DROP, dropValueGrams = 20_000L), isNew = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DECREASE_DROP_VALUE).performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DROP_VALUE).assertTextContains("17.5")

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_INCREASE_DROP_VALUE).performClick()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DROP_VALUE).assertTextContains("20")
    }

    @Test
    fun aRungThatContinuesARun_isNotAskedForTheValue() {
        // B120: `holdsTheRunValue` is "this row **opens** the run", not "a drop is allowed here" — a rung
        // appended to an existing run inherits the value, so the dialog must not demand a second one. The
        // value it must not write is the half that made the write boundary refuse the row.
        show(initial = TemplateSetEdit(role = SetType.DROP), holdsTheRunValue = false)

        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_DROP_VALUE).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.TEMPLATE_SET_SAVE).performClick()

        assertEquals(SetType.DROP, saved?.role)
        assertNull("and it writes no value of its own", saved?.dropValueGrams)
    }
}
