package com.example.androidapp.ui.components

import android.content.Context
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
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
 * Muscle feel is five chips, *None* and the four levels (N381): a rating that was never given opens on
 * *None*, so *Save* without a tap writes no feel, and choosing *None* takes a recorded one away. The joint
 * half is picked from the body's joints with left and right apart, each with its own stepper.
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
    fun savingWithoutChoosingAFeel_recordsNoFeel() {
        // N381: absence is a real answer, and the old high default wrote one nobody gave. The dialog opens
        // on None, so Save without a tap stores no feel.
        show()

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_NONE).assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertTrue(saveCalled)
        assertEquals(null to emptyList<JointPain>(), saved)
    }

    @Test
    fun choosingNone_recordsNoFeelWithTheJoints() {
        // A joint can be recorded without claiming how the whole exercise felt; None states that, and it
        // takes a recorded level away in one tap.
        show(
            initialFeel = Level.MEDIUM,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)),
        )

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_NONE).performClick()
        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.MEDIUM.name))
            .assertIsNotSelected()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertTrue(saveCalled)
        assertEquals(null to listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)), saved)
    }

    @Test
    fun aNoneFeel_canBeChosenAgain() {
        show(initialFeel = Level.MEDIUM)
        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_NONE).performClick()

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.HIGH.name)).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(Level.HIGH to emptyList<JointPain>(), saved)
    }

    @Test
    fun anExistingJointsOnlyRating_opensOnNone() {
        // The absence a rating can hold is not turned into a level by opening it: a joint with no feel is
        // a complete answer, and Save writes it back unchanged.
        show(
            initialFeel = null,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)),
        )

        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_NONE).assertIsSelected()
        Level.entries.forEach { level ->
            composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(level.name))
                .assertIsNotSelected()
        }
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(null to listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)), saved)
    }

    @Test
    fun choosingALevel_isReportedOnSave() {
        show()

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.HIGH.name)).performClick()
        composeTestRule.onNodeWithTag(TestTags.RATING_SAVE).performClick()

        assertEquals(Level.HIGH to emptyList<JointPain>(), saved)
    }

    @Test
    fun everyLevel_isOffered_once() {
        show()

        Level.entries.forEach { level ->
            val chip = composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(level.name))
            chip.assertIsNotSelected()
            chip.performClick()
            chip.assertIsSelected()
        }
    }

    @Test
    fun existingRatings_arePrefilled() {
        show(
            initialFeel = Level.VERY_HIGH,
            initialJoints = listOf(JointPain(Joint.KNEE, Side.LEFT, Level.MEDIUM)),
        )

        composeTestRule.onNodeWithTag(TestTags.ratingMuscleLevel(Level.VERY_HIGH.name))
            .assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.RATING_MUSCLE_NONE).assertIsNotSelected()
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
