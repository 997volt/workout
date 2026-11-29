package com.example.androidapp.ui.components

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.R
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.jointSiteKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * How an exercise felt — muscle feel and the picked joints (ROADMAP N8, N63).
 *
 * Both halves are four levels now (N381), so what matters here is what each records: **nothing** starts
 * chosen, so saving without touching a chip writes no feel rather than a number nobody picked; one tap
 * chooses a level and another clears it; dismissing is not a write; and the joint half is picked from
 * the body's joints with left and right apart and a level of its own.
 */
@RunWith(AndroidJUnit4::class)
class ExerciseRatingDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var saved: Pair<Level?, List<JointPain>>? = null
    private var saveCalled = false
    private var dismissed = false

    private fun show(
        initialFeel: Level? = null,
        initialJoints: List<JointPain> = emptyList(),
    ) {
        composeTestRule.setContent {
            ExerciseRatingDialog(
                initialMuscleFeel = initialFeel,
                initialJoints = initialJoints,
                onDismiss = { dismissed = true },
                onSave = { feel, joints ->
                    saved = feel to joints
                    saveCalled = true
                },
            )
        }
    }

    /** Adds one joint the way a thumb does: open the picker, tap the site. */
    private fun pick(joint: Joint, side: Side) {
        composeTestRule.onNodeWithTag(TestTags.Rating.JOINT_ADD).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointOption(jointSiteKey(joint, side))).performClick()
    }

    @Test
    fun savingWithoutChoosingAFeel_recordsNothing() {
        // The stepper this replaced always showed a number, so Save carried it (N8's 7). A level has a
        // state for "not recorded" — no chip chosen — and saving that writes no rating at all, which is
        // the absence the app already stores for a sore list nobody filled in (N381).
        show()

        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertTrue(saveCalled)
        assertEquals(null to emptyList<JointPain>(), saved)
    }

    @Test
    fun choosingAFeel_isReportedOnSave() {
        show()

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.HIGH)).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(Level.HIGH to emptyList<JointPain>(), saved)
    }

    @Test
    fun choosingTheChosenChip_clearsTheFeelAgain() {
        // The way a recorded feel is taken back: the field is optional, so the chip that is on is also
        // the control that takes it off.
        show(initialFeel = Level.MEDIUM)

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.MEDIUM)).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(null to emptyList<JointPain>(), saved)
    }

    @Test
    fun oneFeelIsChosen_atATime() {
        show(initialFeel = Level.LOW)

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.VERY_HIGH)).performClick()

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.VERY_HIGH)).assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.LOW)).assertIsNotSelected()
    }

    @Test
    fun everyLevel_isOffered() {
        show()

        Level.entries.forEach { level ->
            composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(level)).assertIsDisplayed()
        }
    }

    @Test
    fun existingRatings_arePrefilled() {
        show(
            initialFeel = Level.VERY_HIGH,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)),
        )

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.VERY_HIGH)).assertIsSelected()
        val site = jointSiteKey(Joint.KNEE, Side.LEFT)
        composeTestRule.onNodeWithTag(TestTags.Rating.jointRow(site)).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site, Level.MEDIUM)).assertIsSelected()
    }

    @Test
    fun theMuscleScale_saysWhatItsEndsMean() {
        // ROADMAP N12: the level is chosen here, so the meaning of its ends has to be here — that is what
        // keeps a *high* this month comparable to a *high* next month.
        show()

        composeTestRule.onNodeWithText(muscleAnchors()).assertExists()
    }

    /** Read from resources, so a reworded anchor does not break the test. */
    private fun muscleAnchors(): String =
        ApplicationProvider.getApplicationContext<Context>().getString(R.string.rating_muscle_anchors)

    @Test
    fun pickingAJoint_addsIt_atTheBottomOfTheScale() {
        show()

        pick(Joint.SHOULDER, Side.LEFT)

        val site = jointSiteKey(Joint.SHOULDER, Side.LEFT)
        composeTestRule.onNodeWithTag(TestTags.Rating.jointRow(site)).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site, Level.LOW)).assertIsSelected()
    }

    @Test
    fun leftAndRight_areSeparateEntries() {
        // ROADMAP N63: "knee high" is half a sentence, so the two sides are two picks.
        show(initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.HIGH)))

        composeTestRule.onNodeWithTag(TestTags.Rating.JOINT_ADD).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.Rating.jointOption(jointSiteKey(Joint.KNEE, Side.LEFT)))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointOption(jointSiteKey(Joint.KNEE, Side.RIGHT)))
            .assertExists()
    }

    @Test
    fun aCentralJoint_isOfferedOnlyAsCentre() {
        // NECK and LOWER_BACK have no left and right (ROADMAP N63).
        show()

        composeTestRule.onNodeWithTag(TestTags.Rating.JOINT_ADD).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.Rating.jointOption(jointSiteKey(Joint.NECK, Side.CENTRE)))
            .assertExists()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointOption(jointSiteKey(Joint.NECK, Side.LEFT)))
            .assertDoesNotExist()
    }

    @Test
    fun aJointsLevel_movesInOneTap_andTheOthersGoOff() {
        show(initialJoints = listOf(JointPain(Joint.ANKLE, Side.RIGHT, Level.LOW)))

        val site = jointSiteKey(Joint.ANKLE, Side.RIGHT)
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site, Level.HIGH)).performClick()

        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site, Level.HIGH)).assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site, Level.LOW)).assertIsNotSelected()
    }

    @Test
    fun removingAJoint_takesItOffTheList() {
        show(
            initialJoints = listOf(
                JointPain(Joint.KNEE, Side.LEFT, Level.HIGH),
                JointPain(Joint.ELBOW, Side.RIGHT, Level.MEDIUM),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Rating.jointRemove(jointSiteKey(Joint.KNEE, Side.LEFT)))
            .performClick()

        composeTestRule.onNodeWithTag(TestTags.Rating.jointRow(jointSiteKey(Joint.KNEE, Side.LEFT)))
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointRow(jointSiteKey(Joint.ELBOW, Side.RIGHT)))
            .assertExists()
    }

    @Test
    fun saving_reportsTheMuscleFeelAndTheWholeList() {
        show(
            initialFeel = Level.VERY_HIGH,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.HIGH)),
        )

        pick(Joint.SHOULDER, Side.RIGHT)
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(
            Level.VERY_HIGH to listOf(
                JointPain(Joint.KNEE, Side.LEFT, Level.HIGH),
                JointPain(Joint.SHOULDER, Side.RIGHT, Level.LOW),
            ),
            saved,
        )
    }

    @Test
    fun dismissing_writesNothing() {
        show()

        composeTestRule.onNodeWithTag(TestTags.RATING_DISMISS).performClick()

        assertTrue(dismissed)
        assertFalse(saveCalled)
    }
}
