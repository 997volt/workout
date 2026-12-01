package com.example.androidapp.ui.components

import android.content.Context
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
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
 * Both halves are four levels stepped with the old −/+ control (N381): muscle feel opens on *high*, so
 * saving without touching it still records an answer, *Clear* states the absence the old form could not,
 * the buttons stop at the ends of the scale, and the joint half is picked from the body's joints with left
 * and right apart and a level of its own.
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
    fun savingWithoutTouchingTheStepper_recordsItsStartingPoint() {
        // The old stepper always showed a number, 7, so Save carried it (N8). A level always shows one
        // too, and the one it opens on is the level 7 became: high (N381).
        show()

        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertTrue(saveCalled)
        assertEquals(Level.HIGH to emptyList<JointPain>(), saved)
    }

    @Test
    fun clearingTheFeel_recordsNoFeelWithTheJoints() {
        // N381: absence is a real answer, not a level. A joint can be recorded without claiming how the
        // whole exercise felt, which is what the chip that could be switched off used to allow.
        show(
            initialFeel = Level.MEDIUM,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)),
        )

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_CLEAR).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_FIELD).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertTrue(saveCalled)
        assertEquals(null to listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)), saved)
    }

    @Test
    fun aClearedFeel_canBeOpenedAgain() {
        show(initialFeel = Level.MEDIUM)
        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_CLEAR).performClick()

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_ADD).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_FIELD).assertTextEquals(Level.HIGH.label)
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(Level.HIGH to emptyList<JointPain>(), saved)
    }

    @Test
    fun anExistingJointsOnlyRating_opensWithoutAFeel() {
        // The absence a 2.36 rating could hold is not turned into a level by opening it: a joint with no
        // feel is a complete answer, and Save must write it back unchanged.
        show(
            initialFeel = null,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)),
        )

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_FIELD).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(null to listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)), saved)
    }

    @Test
    fun steppingTheMuscleFeel_isReportedOnSave() {
        show()

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_INCREASE).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(Level.VERY_HIGH to emptyList<JointPain>(), saved)
    }

    @Test
    fun everyLevel_isOnTheMuscleScale() {
        show(initialFeel = Level.LOW)

        Level.entries.drop(1).forEach { level ->
            composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_INCREASE).performClick()
            composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_FIELD).assertTextEquals(level.label)
        }
    }

    @Test
    fun theMuscleStepper_stopsAtTheTopOfTheScale() {
        // A stepper cannot leave the scale, so there is no value to refuse: the end's button is the one
        // that is disabled, the shape the scored picks already use.
        show(initialFeel = Level.VERY_HIGH)

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_INCREASE).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_DECREASE).assertIsEnabled()
    }

    @Test
    fun theMuscleStepper_stopsAtTheBottomOfTheScale() {
        show(initialFeel = Level.LOW)

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_DECREASE).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_INCREASE).assertIsEnabled()
    }

    @Test
    fun existingRatings_arePrefilled() {
        show(
            initialFeel = Level.VERY_HIGH,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)),
        )

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_FIELD).assertTextEquals(Level.VERY_HIGH.label)
        val site = jointSiteKey(Joint.KNEE, Side.LEFT)
        composeTestRule.onNodeWithTag(TestTags.Rating.jointRow(site)).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site))
            .assertTextEquals(Level.MEDIUM.label)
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
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site)).assertTextEquals(Level.LOW.label)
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
    fun raisingAndLoweringAJointsLevel_movesItOneLevelAtATime() {
        show(initialJoints = listOf(JointPain(Joint.ANKLE, Side.RIGHT, Level.LOW)))

        val site = jointSiteKey(Joint.ANKLE, Side.RIGHT)
        composeTestRule.onNodeWithTag(TestTags.Rating.jointIncrease(site)).performClick()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site)).assertTextEquals(Level.MEDIUM.label)

        composeTestRule.onNodeWithTag(TestTags.Rating.jointIncrease(site)).performClick()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site)).assertTextEquals(Level.HIGH.label)

        composeTestRule.onNodeWithTag(TestTags.Rating.jointDecrease(site)).performClick()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointLevel(site)).assertTextEquals(Level.MEDIUM.label)
    }

    @Test
    fun theJointStepper_stopsAtTheEndsOfTheScale() {
        show(
            initialJoints = listOf(
                JointPain(Joint.WRIST, Side.LEFT, Level.LOW),
                JointPain(Joint.HIP, Side.RIGHT, Level.VERY_HIGH),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Rating.jointDecrease(jointSiteKey(Joint.WRIST, Side.LEFT)))
            .assertIsNotEnabled()
        composeTestRule.onNodeWithTag(TestTags.Rating.jointIncrease(jointSiteKey(Joint.HIP, Side.RIGHT)))
            .assertIsNotEnabled()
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
