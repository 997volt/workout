package com.example.androidapp.ui.exercises

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.R
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Exercise
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.PersonalRecords
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.RowKind
import com.example.androidapp.domain.model.SetEntry
import com.example.androidapp.ui.components.TestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.IOException
import java.time.Instant

/**
 * The detail screen's edit mode (ROADMAP N2, N5).
 *
 * The stateless composable is driven with a fixed state, so these are about the
 * wiring a unit test cannot see: which exercises offer Edit, and whether the form
 * reports what was chosen.
 *
 * Pinned to a phone-sized window: the form is taller than Robolectric's default
 * display, and a control pushed off-screen is a test artifact rather than a
 * behaviour change.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class ExerciseDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var mergeRequested = 0

    private fun show(
        state: ExerciseDetailUiState,
        onEdit: () -> Unit = {},
        onCancelEdit: () -> Unit = {},
        onSave: (ExerciseEdit) -> Unit = {},
    ) {
        composeTestRule.setContent {
            ExerciseDetailScreen(
                state = state,
                onBack = {},
                onEdit = onEdit,
                onCancelEdit = onCancelEdit,
                onSave = onSave,
                onMerge = { mergeRequested++ },
                onOpenTrends = { _ -> },
            )
        }
    }

    @Test
    fun aLongName_staysInTheTopBar_andLeavesItsActionsReachable() {
        // B369: the title is one line with ellipsis, so a user-authored name cannot push Edit off the bar.
        val longName = "McGregor Single-Leg Romanian Deadlift With A Very Long Name"
        show(ExerciseDetailUiState(isLoading = false, exercise = custom.copy(name = longName)))

        composeTestRule.onNodeWithText(longName).assertIsDisplayed()
        composeTestRule.onNodeWithText(longName.uppercase()).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT).assertIsDisplayed()
    }

    @Test
    fun aMovementsMergeAction_isOffered_andReported() {
        // ROADMAP N245: the action lives in the overflow so the top bar keeps Trends and Edit, and it is only
        // offered for a movement — a category has no history to move.
        val movement = Exercise(
            id = "custom-1",
            name = "Sled Push",
            primaryMuscle = MuscleGroup.OTHER,
            equipment = Equipment.OTHER,
            movementPattern = MovementPattern.OTHER,
        )
        show(ExerciseDetailUiState(isLoading = false, exercise = movement))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_MORE).performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_MERGE).performClick()

        assertEquals("the menu's action reached the route", 1, mergeRequested)
    }

    @Test
    fun theMovementsOwnAnswerToDoneIsOffered_andReported() {
        // ROADMAP N235: null is *App default*, which is why there are four chips rather than the settings
        // screen's three — a three-way control would have to express "follow the app" as one of the answers,
        // which is what an override is not.
        var saved: ExerciseEdit? = null
        show(
            ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = custom),
            onSave = { saved = it },
        )

        // All four are offered, and the two that are not the default are real chips rather than labels. The
        // field's own row scrolls horizontally inside the form's vertical scroll, so the form is scrolled to
        // the row first — the secondary chips (N403) put it below the fold.
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_REST).performScrollTo()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_PROGRESSION_DEFAULT)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_PROGRESSION_SUGGEST)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_PROGRESSION_APPLY)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_PROGRESSION_OFF).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(ProgressionMode.OFF, saved?.progressionMode)
    }

    @Test
    fun theHistorySection_saysWhenTheLiftWasLastTrained_andItsBest() {
        // ROADMAP N233: the section the screen used to apologise for.
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = custom,
                history = ExerciseHistoryUi(
                    lastTrainedAt = Instant.parse("2026-10-01T07:00:00Z"),
                    lastSets = listOf(
                        SetEntry(
                            id = "set-1",
                            sessionExerciseId = "se-1",
                            setIndex = 0,
                            reps = 5,
                            weightGrams = 100_000L,
                        ),
                    ),
                    records = PersonalRecords(bestByReps = mapOf(5 to 110_000L), longestHoldSeconds = 90),
                ),
            ),
        )

        // The section sits under the taxonomy rows, so reaching it is a scroll — the same way a lifter
        // reaches it.
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_HISTORY).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_HISTORY_LAST_TRAINED)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_HISTORY_BEST_HOLD)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("5 reps · 110 kg", substring = true).assertExists()
        composeTestRule.onNodeWithText("100 kg × 5", substring = true).assertExists()
    }

    @Test
    fun theHistorySection_readsTheExercisesOwnUnit() {
        // B317: the section resolved its unit itself instead of through exerciseWeightUnit, so a movement
        // read in pounds had its best stated in kilograms.
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = custom.copy(weightUnit = WeightUnit.POUNDS),
                history = ExerciseHistoryUi(
                    lastTrainedAt = Instant.parse("2026-10-01T07:00:00Z"),
                    records = PersonalRecords(bestByReps = mapOf(5 to 110_000L)),
                ),
            ),
        )

        composeTestRule.onNodeWithText("5 reps", substring = true)
            .performScrollTo()
            .assertTextContains("lb", substring = true)
        composeTestRule.onNodeWithText("110 kg", substring = true).assertDoesNotExist()
    }

    @Test
    fun aMovementWithNoSessions_saysSoRatherThanShowingAnEmptySection() {
        show(ExerciseDetailUiState(isLoading = false, exercise = custom))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_HISTORY_EMPTY).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_HISTORY_LAST_TRAINED).assertDoesNotExist()
    }

    @Test
    fun aFailedHistoryRead_isSaidInsideTheSection_notAsThePage() {
        // The exercise is still readable; what is missing is one section, and an empty one would read as
        // "never trained" (N233).
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = custom,
                historyError = DataError.Storage(IOException("database is locked")),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_HISTORY_ERROR).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_HISTORY_EMPTY).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT).assertIsDisplayed()
    }

    private fun customState(isEditing: Boolean) = ExerciseDetailUiState(
        isLoading = false,
        isEditing = isEditing,
        exercise = custom,
    )

    @Test
    fun aSeededExercise_isAlsoEditable() {
        // N5 reversed N2's custom-only rule: a seeded exercise must be editable
        // too, and that is safe because the seeder never updates an existing row.
        var edit = false
        show(ExerciseDetailUiState(isLoading = false, exercise = seeded), onEdit = { edit = true })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT).performClick()

        assertTrue("the edit action should be wired through", edit)
    }

    @Test
    fun theWeightUnit_isShownAsTheInForceOne() {
        // ROADMAP N64: the row says what is in force and where it comes from — "App default (kg)" —
        // rather than a bare unit that would read as this exercise's own setting.
        show(customState(isEditing = false))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_WEIGHT_UNIT).assertExists()
    }

    @Test
    fun theWeightUnit_isATripleChoice_whenEditing() {
        // Null is a real answer here — "follow the app" — so the form offers three chips, which is
        // why it is not the two-way control the settings screen uses (ROADMAP N64).
        show(customState(isEditing = true))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_WEIGHT_UNIT_DEFAULT).assertExists()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_WEIGHT_UNIT_KG).assertExists()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_WEIGHT_UNIT_LB).assertExists()
    }

    @Test
    fun aCustomExercise_offersEdit() {
        var edit = false
        show(customState(isEditing = false), onEdit = { edit = true })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT).performClick()

        assertTrue("the edit action should be wired through", edit)
    }

    @Test
    fun theEditForm_isPrefilledWithTheCurrentName() {
        show(customState(isEditing = true))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_NAME).assertTextContains("Sled Push")
    }

    @Test
    fun theEditForm_isPrefilledWithTheExercisesRestAndCue() {
        show(
            ExerciseDetailUiState(
                isLoading = false,
                isEditing = true,
                exercise = seeded.copy(restSeconds = 180, techniqueNote = "Brace, sit back"),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_REST).assertTextContains("180")
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_CUE).assertTextContains("Brace, sit back")
    }

    @Test
    fun saving_reportsTheEditedName() {
        var saved: ExerciseEdit? = null
        show(customState(isEditing = true), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_NAME).performTextClearance()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_NAME).performTextInput("Sled Push Heavy")
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals("Sled Push Heavy", saved?.name)
        assertEquals(MuscleGroup.OTHER, saved?.primaryMuscle)
    }

    @Test
    fun saving_reportsTheRestAndCue() {
        var saved: ExerciseEdit? = null
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_REST).performTextInput("180")
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_CUE).performTextInput("Brace, sit back")
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(180, saved?.restSeconds)
        assertEquals("Brace, sit back", saved?.techniqueNote)
    }

    @Test
    fun theBodyweightSwitch_isOffForAMovement_andReportsWhatWasChosen() {
        // ROADMAP N219: the flag is a property of the movement, so it is offered once here rather than asked
        // on every set. Off is the ordinary movement, which is what every exercise was before this existed.
        var saved: ExerciseEdit? = null
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_BODYWEIGHT).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(true, saved?.isBodyweight)
    }

    @Test
    fun theTimedSwitch_isOffForAMovement_andReportsWhatWasChosen() {
        // ROADMAP N220: a hold is a property of the movement, offered once rather than asked per set.
        var saved: ExerciseEdit? = null
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_TIMED).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(true, saved?.isTimed)
    }

    @Test
    fun theTwoFlagsAreNamed_forAScreenReader() {
        // B252: a bare switch beside a label announces "Switch, off" and leaves which flag to be guessed.
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded))

        composeTestRule.onNodeWithContentDescription("Bodyweight exercise").assertExists()
        composeTestRule.onNodeWithContentDescription("Timed exercise").assertExists()
    }

    @Test
    fun anUnparseableRest_disablesSave_ratherThanGuessingASecondsValue() {
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_REST).performTextInput("soon")

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).assertIsNotEnabled()
    }

    @Test
    fun choosingAMuscle_reportsItOnSave() {
        var saved: ExerciseEdit? = null
        show(customState(isEditing = true), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.Muscle.FIELD).performClick()
        // By tag, not by label: the same muscle now names a secondary chip as well (N403), so "Chest" is
        // two controls.
        composeTestRule.onNodeWithTag(TestTags.Muscle.option("CHEST")).performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(MuscleGroup.CHEST, saved?.primaryMuscle)
    }

    @Test
    fun theWeightStep_isTypedInTheExercisesUnit_andSaved() {
        // ROADMAP N77: 5 in the step field, with this exercise read in kilograms, is 5000 g on disk.
        var saved: ExerciseEdit? = null
        show(customState(isEditing = true), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_STEP).performTextInput("5")
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(5_000L, saved?.stepGrams)
    }

    @Test
    fun switchingTheUnit_carriesTheTypedStepRatherThanReinterpretingIt() {
        // ROADMAP B66: the step is a load in grams and the field's text is only how it reads, so a unit
        // change while the form is open has to carry the number. "5" typed in kilograms and then read
        // as pounds would store 2268 g — a different step from the one the lifter asked for.
        var saved: ExerciseEdit? = null
        show(customState(isEditing = true), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_STEP).performTextInput("5")
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_WEIGHT_UNIT_LB).performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        // The field shows a tenth of a unit, so re-expressing 5 kg in pounds lands within one of those
        // tenths rather than exactly — 4990 g, which reads as "5 kg" and as "11 lb" either way. What
        // must not happen is the text being read as 5 lb, which is 2268 g: a different step entirely.
        val step = requireNotNull(saved?.stepGrams) { "the form must save a step" }
        assertTrue("re-expressed, not reinterpreted: $step g", step in 4_955L..5_045L)
    }

    @Test
    fun aStepOfZero_disablesSave() {
        // Zero is not a small step, it is no step: the ± buttons would do nothing and the warm-up
        // ramp divides by it, so the form refuses it rather than storing it (N77).
        show(customState(isEditing = true))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_STEP).performTextInput("0")

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).assertIsNotEnabled()
    }

    @Test
    fun aStoredStep_isShownAsThisExercisesOwn() {
        // The default names the step in force too, the shape the unit row uses: a bare number would
        // read as this exercise's own setting when it is the unit's (N77).
        show(ExerciseDetailUiState(isLoading = false, exercise = custom.copy(stepGrams = 5_000L)))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_WEIGHT_STEP).assertExists()
    }

    @Test
    fun theBackGroups_areAllOptions() {
        // The three groups *Back* split into are each an option, addressed by the enum's name rather
        // than its label (B71): the labels are enum literals today and a translated one would
        // otherwise read as a missing option.
        show(customState(isEditing = true))

        composeTestRule.onNodeWithTag(TestTags.Muscle.FIELD).performClick()

        composeTestRule.onNodeWithTag(TestTags.Muscle.option("LATS")).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Muscle.option("UPPER_BACK")).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Muscle.option("LOWER_BACK")).assertExists()
        composeTestRule.onNodeWithTag(TestTags.Muscle.option("ADDUCTORS")).assertExists()
    }

    @Test
    fun clearingTheName_disablesSave() {
        show(customState(isEditing = true))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_NAME).performTextClearance()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).assertIsNotEnabled()
    }

    @Test
    fun cancel_reportsThatEditingStopped() {
        var cancelled = false
        show(customState(isEditing = true), onCancelEdit = { cancelled = true })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_CANCEL).performScrollTo().performClick()

        assertTrue("cancel should leave the form", cancelled)
    }

    @Test
    fun theReadOnlyView_showsEachAttributeOnItsOwnRow() {
        show(ExerciseDetailUiState(isLoading = false, exercise = seeded))

        composeTestRule.onNodeWithText("Primary muscle").assertIsDisplayed()
        composeTestRule.onNodeWithText("Quads").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Barbell").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun anUnsetRest_readsAsTheAppDefault_ratherThanNothing() {
        // N5: unset means the 90 s default will actually run, so saying so beats a
        // bare dash the user has to interpret.
        show(ExerciseDetailUiState(isLoading = false, exercise = seeded.copy(restSeconds = null)))

        composeTestRule.onNodeWithText("Default (1:30)").assertIsDisplayed()
    }

    @Test
    fun anExercisesOwnRest_isShownInItsPlace() {
        show(ExerciseDetailUiState(isLoading = false, exercise = seeded.copy(restSeconds = 180)))

        composeTestRule.onNodeWithText("3:00").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun anExercisesZeroRest_readsAsNone_ratherThanARestThatRanOut() {
        // ROADMAP N45: a stored zero is a deliberate "no rest", and 0:00 would read as one that
        // ended instead — two intentions, two words.
        // A cue is set so the only "None" on screen is the rest's: the cue's own empty state uses
        // the same word.
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = seeded.copy(restSeconds = 0, techniqueNote = "Brace"),
            ),
        )

        composeTestRule.onNodeWithText("None").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aZeroRest_isAccepted_asNoRest() {
        // ROADMAP N45: the field stops calling zero an error. It is a value, and Save takes it.
        var saved: ExerciseEdit? = null
        show(
            ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded),
            onSave = { saved = it },
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_REST).performTextInput("0")
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).assertIsEnabled().performScrollTo().performClick()

        assertEquals(0, saved?.restSeconds)
    }

    @Test
    fun anUnsetCue_readsAsNone() {
        show(ExerciseDetailUiState(isLoading = false, exercise = seeded.copy(techniqueNote = null)))

        composeTestRule.onNodeWithText("Technique cue").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("None").performScrollTo().assertIsDisplayed()
    }

    private companion object {
        val seeded = Exercise(
            id = "back-squat",
            name = "Back Squat",
            primaryMuscle = MuscleGroup.QUADS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES),
            equipment = Equipment.BARBELL,
            movementPattern = MovementPattern.SQUAT,
        )

        val custom = Exercise(
            id = "custom-1",
            name = "Sled Push",
            primaryMuscle = MuscleGroup.OTHER,
            equipment = Equipment.OTHER,
            movementPattern = MovementPattern.OTHER,
        )

        val bench = Exercise(
            id = "cat-bench",
            name = "Bench Press",
            primaryMuscle = MuscleGroup.CHEST,
            equipment = Equipment.OTHER,
            movementPattern = MovementPattern.PRESS,
            rowKind = RowKind.CATEGORY,
        )
    }

    @Test
    fun aFiledMovement_namesItsFamily_andTakesTheMuscleFromIt() {
        // ROADMAP N95: the child reads the head's primary muscle rather than holding a copy, and a head that
        // has been removed still names it (N58's rule). Both are one row on the detail screen because they
        // answer one question — what is this filed under.
        // The row states no muscle of its own (N103), which is what leaves the head's readable.
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = seeded.copy(parentId = "cat-bench", primaryMuscle = null),
                head = bench,
                headName = "Bench Press",
                ancestors = listOf(bench),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_DETAIL_CATEGORY).assertIsDisplayed()
        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        // `bench` says Chest and the row states none of its own, so reading Chest is the inheritance working.
        composeTestRule.onNodeWithText("Chest").assertIsDisplayed()
    }

    @Test
    fun anUnfiledMovement_namesNoFamily() {
        show(ExerciseDetailUiState(isLoading = false, exercise = seeded))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_DETAIL_CATEGORY).assertDoesNotExist()
        composeTestRule.onNodeWithText("Quads").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun theEditor_callsTheInheritedPrimaryInherited_andNamesItsValue() {
        // N414: the editor used to print "None · Adductors" beside a literal Adductors option, so the
        // inherited state read as a second muscle. It now says whose value it is reading.
        val category = bench.copy(
            id = "cat-adductors",
            name = "Adductors",
            primaryMuscle = MuscleGroup.ADDUCTORS,
        )
        val movement = seeded.copy(
            id = "hip-adduction",
            name = "Hip Adduction",
            parentId = category.id,
            primaryMuscle = null,
            movementPattern = null,
        )
        show(
            ExerciseDetailUiState(
                isLoading = false,
                isEditing = true,
                exercise = movement,
                head = category,
                headName = category.name,
                ancestors = listOf(category),
                categoryOptions = listOf(category),
            ),
        )

        fun fieldTexts(): List<String> =
            composeTestRule.onNodeWithTag(TestTags.Muscle.FIELD)
                .fetchSemanticsNode()
                .config[SemanticsProperties.Text]
                .map { it.text }

        composeTestRule.onNodeWithTag(TestTags.Muscle.FIELD)
            .performScrollTo()
            .assertTextContains("Inherited · Adductors")
        assertTrue(fieldTexts().contains("Inherited · Adductors"))

        composeTestRule.onNodeWithTag(TestTags.Muscle.FIELD).performClick()
        composeTestRule.onNodeWithTag(TestTags.Muscle.option("ADDUCTORS"))
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertTrue("the explicit pick replaces the inherited label", fieldTexts().contains("Adductors"))
        assertTrue(fieldTexts().none { it == "Inherited · Adductors" })

        composeTestRule.onNodeWithTag(TestTags.Muscle.FIELD).performClick()
        composeTestRule.onNodeWithTag(TestTags.Muscle.PRIMARY_INHERIT).performClick()
        composeTestRule.waitForIdle()
        assertTrue("the inherited choice names the family's value again", "Inherited · Adductors" in fieldTexts())
    }

    @Test
    fun aMovementsTaxonomy_isResolvedFromItsCategory() {
        // ROADMAP N96, N103, N110: a movement states its equipment and reads the pattern and the muscle from
        // the category it is filed under. The read view draws the resolved answer rather than the row's nulls.
        val category = bench.copy(movementPattern = MovementPattern.PRESS, primaryMuscle = MuscleGroup.CHEST)
        val movement = seeded.copy(
            id = "barbell-bench-press",
            name = "Barbell Bench Press",
            parentId = category.id,
            movementPattern = null,
            primaryMuscle = null,
            equipment = Equipment.BARBELL,
        )
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = movement,
                head = category,
                headName = "Bench Press",
                ancestors = listOf(category),
            ),
        )

        composeTestRule.onNodeWithText("Movement pattern").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Press").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Chest").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Barbell").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aRowWhoseTaxonomyNothingStates_saysNoneRatherThanInventingOne() {
        // A row nothing states a muscle, an equipment or a pattern for (N103) shows what it has: `None` for
        // the two rows that always draw, and no Pattern row at all.
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = Exercise(id = "mine", name = "My Movement"),
                ancestors = emptyList(),
            ),
        )

        composeTestRule.onNodeWithText("Movement pattern").assertDoesNotExist()
        // Every row that always draws says so rather than inventing a value: primary, secondary and equipment
        // have nothing stated anywhere, and the cue is unset.
        composeTestRule.onAllNodesWithText("None").assertCountEquals(4)
    }

    @Test
    fun theEditor_filesAMovementUnderACategory_andCanUnfileIt() {
        // *Move to category* is one field of the row rather than a flow of its own (N95), so the picker is
        // in the form and what it writes travels out with the save.
        var saved: ExerciseEdit? = null
        show(
            ExerciseDetailUiState(
                isLoading = false,
                isEditing = true,
                exercise = seeded,
                categoryOptions = listOf(bench),
            ),
            onSave = { saved = it },
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_CATEGORY).assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_CATEGORY).performClick()
        composeTestRule.onNodeWithTag(TestTags.exerciseCategoryOption("cat-bench")).performClick()

        // Addressed by the semantics action rather than by a tap: the form is scrolled to the bottom in this
        // viewport, and what this asserts is the write the button performs rather than where it sits.
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE)
            .performSemanticsAction(SemanticsActions.OnClick)

        assertEquals("cat-bench", saved?.parentId)
    }

    @Test
    fun aCategorysEditor_offersNoCategoryPicker() {
        // A head sits at the top level, so there is nowhere to file it (N95).
        show(
            ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = bench),
        )

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_CATEGORY).assertDoesNotExist()
    }

    @Test
    fun theStatedSecondaries_arePrefilledInTheForm() {
        // N403: the form edits the row's **own** list. The family's list is what the inherit chip states,
        // so a seeded movement's own secondaries open selected and the inherit chip does not.
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded))

        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES"))
            .performScrollTo()
            .assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.Muscle.SECONDARY_INHERIT).assertIsNotSelected()
    }

    @Test
    fun aSecondaryPick_isReported() {
        var saved: ExerciseEdit? = null
        show(customState(isEditing = true), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES"))
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("CORE"))
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(setOf(MuscleGroup.GLUTES, MuscleGroup.CORE), saved?.secondaryMuscles?.toSet())
    }

    @Test
    fun tappingAChosenSecondary_takesItBack() {
        // One chip toggles one muscle, the rule the progression chips follow (N235): a pick with no visible
        // way back is the thing the field exists to avoid.
        var saved: ExerciseEdit? = null
        show(customState(isEditing = true), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES"))
            .performScrollTo()
            .performClick()
            .assertIsSelected()
        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES"))
            .performClick()
            .assertIsNotSelected()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(emptyList<MuscleGroup>(), saved?.secondaryMuscles)
    }

    @Test
    fun theInheritChip_clearsTheStatedList() {
        // Empty means inherit (N403): the chip is a clear, not a second stored state.
        var saved: ExerciseEdit? = null
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.Muscle.SECONDARY_INHERIT).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES")).assertIsNotSelected()
        composeTestRule.onNodeWithTag(TestTags.Muscle.SECONDARY_INHERIT).assertIsSelected()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(emptyList<MuscleGroup>(), saved?.secondaryMuscles)
    }

    @Test
    fun theInheritChip_namesTheListItWouldRead() {
        // N403: *not stated* has to say what it resolves to, or the inherited list is invisible in the form.
        val family = bench.copy(secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.CORE))
        show(
            ExerciseDetailUiState(
                isLoading = false,
                isEditing = true,
                exercise = seeded.copy(secondaryMuscles = emptyList(), parentId = "cat-bench"),
                ancestors = listOf(family),
            ),
        )

        composeTestRule.onNodeWithTag(TestTags.Muscle.SECONDARY_INHERIT)
            .performScrollTo()
            .assertTextContains("Not stated — reads Glutes, Core from Bench Press")
    }

    @Test
    fun thePrimaryMuscle_isNotOfferedAsASecondary() {
        // N403, N122: a muscle named by both fields would count one set twice in the balance read.
        show(customState(isEditing = true))

        composeTestRule.onNodeWithTag(TestTags.Muscle.SECONDARY_FIELD).performScrollTo()
        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("OTHER")).assertDoesNotExist()
        // With nothing above stating a list, the chip says so plainly rather than naming a source.
        composeTestRule.onNodeWithTag(TestTags.Muscle.SECONDARY_INHERIT).assertTextContains("Not stated")
    }

    @Test
    fun thePrimaryTakenFromASecondary_takesThePickBack() {
        // N403: the chips are drawn minus the primary, so the pick the new primary swallows has to leave the
        // list with it — otherwise the field shows *not stated* selected with a hidden value behind it, and
        // the save drops the value the form never showed.
        var saved: ExerciseEdit? = null
        show(customState(isEditing = true), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES"))
            .performScrollTo()
            .performClick()
            .assertIsSelected()

        composeTestRule.onNodeWithTag(TestTags.Muscle.FIELD).performClick()
        composeTestRule.onNodeWithTag(TestTags.Muscle.option("GLUTES")).performClick()

        // The chip is gone, so the field states *not stated* rather than a list with nothing selected.
        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES")).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.Muscle.SECONDARY_INHERIT).assertIsSelected()

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(MuscleGroup.GLUTES, saved?.primaryMuscle)
        assertEquals(emptyList<MuscleGroup>(), saved?.secondaryMuscles)
    }

    @Test
    fun aRotation_keepsTheSecondaryChoices() {
        // B349, N403: the draft is `rememberSaveable`, so a new field that misses its saver vanishes on a
        // rotation — the one failure here that nothing else would notice.
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent {
            ExerciseDetailScreen(
                state = customState(isEditing = true),
                onBack = {},
                onOpenTrends = {},
                onEdit = {},
                onCancelEdit = {},
                onSave = {},
                onMerge = {},
            )
        }

        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES"))
            .performScrollTo()
            .performClick()
            .assertIsSelected()

        tester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithTag(TestTags.Muscle.secondaryOption("GLUTES"))
            .performScrollTo()
            .assertIsSelected()
    }

    @Test
    fun savingWithoutChangingTheList_keepsIt() {
        // The new field must not become a silent clear: the form carries the stored list through the save.
        var saved: ExerciseEdit? = null
        show(ExerciseDetailUiState(isLoading = false, isEditing = true, exercise = seeded), onSave = { saved = it })

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_EDIT_SAVE).performScrollTo().performClick()

        assertEquals(listOf(MuscleGroup.GLUTES), saved?.secondaryMuscles)
    }

    @Test
    fun theReadRow_stillShowsTheEffectiveList() {
        // N403 leaves the read view as N103 wrote it: the effective list — the family's when the movement
        // states none — rather than a copy of what the form edits.
        val family = bench.copy(secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.CORE))
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = seeded.copy(secondaryMuscles = emptyList(), parentId = "cat-bench"),
                ancestors = listOf(family),
                headName = family.name,
            ),
        )

        composeTestRule.onNodeWithText("Glutes, Core").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aFailedRead_isShownAsAFailure_notAsAMissingExercise() {
        // ROADMAP B4 and the distinction that matters: "we could not read it" and
        // "it is not there" are different sentences, and the state says which.
        show(ExerciseDetailUiState(isLoading = false, error = DataError.Storage(IOException("locked"))))

        composeTestRule.onNodeWithTag(TestTags.EXERCISE_READ_ERROR).assertIsDisplayed()
        composeTestRule.onNodeWithText(notFoundMessage()).assertDoesNotExist()
    }

    /** The "no such exercise" line, read from resources so wording can change. */
    private fun notFoundMessage(): String =
        ApplicationProvider.getApplicationContext<Context>().getString(R.string.exercise_detail_not_found)

    @Test
    fun aHeadThatSaysNothing_leavesTheRowsOwnMuscleOnScreen() {
        // The bug the device caught, at the surface it was visible on: reading the head's field directly here
        // was a second copy of the inheritance rule, so the domain fix did not reach it and a new category
        // blanked the muscle of everything filed under it.
        show(
            ExerciseDetailUiState(
                isLoading = false,
                exercise = seeded.copy(parentId = "cat-bench"),
                head = bench.copy(primaryMuscle = MuscleGroup.OTHER),
                headName = "Bench Press",
            ),
        )

        composeTestRule.onNodeWithText("Quads").assertIsDisplayed()
        composeTestRule.onNodeWithText("Other").assertDoesNotExist()
    }
}
