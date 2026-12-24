package com.example.androidapp.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidapp.R
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.RestTimer
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.effectiveMovementPattern
import com.example.androidapp.domain.effectivePrimaryMuscle
import com.example.androidapp.domain.effectiveSecondaryMuscles
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Exercise
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.RowKind
import com.example.androidapp.ui.components.AppFilterChip
import com.example.androidapp.ui.components.AppTextButton
import com.example.androidapp.ui.components.CenteredMessage
import com.example.androidapp.ui.components.LocalWeightUnit
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.components.dataErrorMessage
import com.example.androidapp.ui.components.exerciseWeightUnit
import com.example.androidapp.ui.components.label
import com.example.androidapp.ui.components.restLabel
import com.example.androidapp.ui.theme.AndroidAppTheme

/** Stateful entry point for the detail destination; reads its id from the route. */
@Composable
fun ExerciseDetailRoute(
    onBack: () -> Unit,
    onOpenTrends: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExerciseDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val candidates by viewModel.mergeCandidates.collectAsStateWithLifecycle()
    val mergeSummary by viewModel.mergeSummary.collectAsStateWithLifecycle()
    var merging by rememberSaveable { mutableStateOf(false) }

    ExerciseDetailScreen(
        state = state,
        onBack = onBack,
        onOpenTrends = onOpenTrends,
        onEdit = viewModel::onEdit,
        onCancelEdit = viewModel::onCancelEdit,
        onSave = viewModel::onSave,
        onMerge = { merging = true },
        modifier = modifier,
    )

    if (merging && mergeSummary == null) {
        MergeMovementDialog(
            sourceName = state.exercise?.name.orEmpty(),
            candidates = candidates,
            error = state.mergeError?.let { dataErrorMessage(it) },
            onConfirm = viewModel::onMerge,
            onDismiss = { merging = false },
        )
    }
    // The row this screen shows no longer exists once the merge lands; say what moved, then leave (N249).
    mergeSummary?.let { settled ->
        MergeConfirmedDialog(summary = settled, onDismiss = onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    state: ExerciseDetailUiState,
    onBack: () -> Unit,
    onOpenTrends: (String) -> Unit,
    onEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSave: (ExerciseEdit) -> Unit,
    onMerge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            ExerciseDetailTopBar(
                state = state,
                onBack = onBack,
                onOpenTrends = onOpenTrends,
                onEdit = onEdit,
                onMerge = onMerge,
            )
        },
    ) { innerPadding ->
        ExerciseDetailBody(
            state = state,
            onCancelEdit = onCancelEdit,
            onSave = onSave,
            // The same inset the workout's and the template editor's bodies carry (B119, B122): the edit
            // form's fields are the screen's own body rather than a dialog's, so nothing else lifts them.
            modifier = Modifier.padding(innerPadding).imePadding(),
        )
    }
}

/**
 * The detail's top bar: the lift's trends, the editor, and the overflow a merge lives in (ROADMAP N17, N2, N245).
 *
 * Split from the screen because the screen crossed the method budget when the merge action arrived — and the
 * bar is the part that changes with the row's kind, which is worth reading on its own.
 */
/**
 * What the screen shows once it has a state: a spinner, a failure, "no such
 * exercise", the edit form, or the exercise itself.
 *
 * Split out because the screen crossed the method limit when B4 added the failure
 * branch — and because the branch order *is* the behaviour worth reading in one
 * piece: a failure must be named before "not found", or a broken read would be
 * reported as a missing exercise.
 */
@Composable
private fun ExerciseDetailBody(
    state: ExerciseDetailUiState,
    onCancelEdit: () -> Unit,
    onSave: (ExerciseEdit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val exercise = state.exercise
    when {
        state.isLoading -> CenteredMessage(
            text = stringResource(R.string.exercise_library_loading),
            showSpinner = true,
            modifier = modifier,
        )

        // A failed read says so, where the exercise would have been (B4).
        state.error != null && !state.isEditing -> CenteredMessage(
            text = dataErrorMessage(state.error),
            showSpinner = false,
            modifier = modifier.testTag(TestTags.EXERCISE_READ_ERROR),
        )

        state.notFound -> CenteredMessage(
            text = stringResource(R.string.exercise_detail_not_found),
            showSpinner = false,
            modifier = modifier,
        )

        exercise != null && state.isEditing -> ExerciseEditForm(
            exercise = exercise,
            error = state.error,
            categoryOptions = state.categoryOptions,
            ancestors = state.ancestors,
            onCancel = onCancelEdit,
            onSave = onSave,
            modifier = modifier,
        )

        exercise != null -> ExerciseDetails(
            exercise = exercise,
            headName = state.headName,
            ancestors = state.ancestors,
            history = state.history,
            historyError = state.historyError,
            modifier = modifier,
        )
    }
}

/**
 * The exercise's own display unit, as a read-only row (ROADMAP N64).
 *
 * "App default" names the unit in force as well as saying where the value comes from: a row reading
 * only "kg" would look like this exercise's own setting, which is the opposite of what it means.
 */
@Composable
private fun WeightUnitRow(exercise: Exercise, modifier: Modifier = Modifier) {
    AttributeRow(
        label = stringResource(R.string.exercise_detail_weight_unit),
        value = exercise.weightUnit?.label()
            ?: stringResource(
                R.string.exercise_detail_weight_unit_default,
                LocalWeightUnit.current.label(),
            ),
        modifier = modifier.testTag(TestTags.EXERCISE_WEIGHT_UNIT),
    )
}

/**
 * The exercise's own weight step, as a read-only row (ROADMAP N77).
 *
 * The default names the step in force as well as saying where it comes from, the shape the unit row
 * beside it uses: "2.5 kg" alone would read as this exercise's own setting rather than the unit's.
 */
@Composable
private fun WeightStepRow(exercise: Exercise, modifier: Modifier = Modifier) {
    val unit = exerciseWeightUnit(exercise.weightUnit)
    AttributeRow(
        label = stringResource(R.string.exercise_detail_weight_step),
        value = exercise.stepGrams?.let {
            stringResource(R.string.exercise_detail_weight_step_value, Weight.format(it, unit), unit.label())
        } ?: stringResource(
            R.string.exercise_detail_weight_step_default,
            Weight.format(Weight.stepGrams(unit), unit),
            unit.label(),
        ),
        modifier = modifier.testTag(TestTags.EXERCISE_WEIGHT_STEP),
    )
}

@Composable
private fun ExerciseDetails(
    exercise: Exercise,
    /** What this row's head is called, or null (ROADMAP N95). Read live, and readable after removal. */
    headName: String?,
    /**
     * Every row above this one, nearest first (ROADMAP N103). The resolvers walk it, so the screen does not
     * keep a second copy of the rule — which is what B96 was.
     */
    ancestors: List<Exercise>,
    /** What the lift's record says (ROADMAP N233). */
    history: ExerciseHistoryUi,
    historyError: DataError?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        FamilyRows(exercise = exercise, headName = headName, ancestors = ancestors)
        HorizontalDivider()

        AttributeRow(
            label = stringResource(R.string.exercise_detail_secondary),
            // The **effective** list (N103): its own when it names one, else the nearest row above that does.
            value = exercise.effectiveSecondaryMuscles(ancestors)
                .joinToString(", ") { it.label }
                .ifEmpty { stringResource(R.string.exercise_detail_none) },
        )
        HorizontalDivider()

        AttributeRow(
            label = stringResource(R.string.exercise_detail_equipment),
            // The movement's **own** equipment, never inherited (N110): a family spans equipment — the
            // lat pulldown family alone holds a cable, a bodyweight and a machine movement — so the category
            // is not the fact's home and there is nothing above to read.
            value = exercise.equipment?.label
                ?: stringResource(R.string.exercise_detail_none),
        )
        HorizontalDivider()

        // The pattern resolves through the chain too (N96, N103) — its own if it states one, else the
        // family's. **Shown only when there is one** — a row in no category, and a row that states none, has
        // no pattern, and a third "None" in this block would say nothing a lifter could act on.
        exercise.effectiveMovementPattern(ancestors)?.let { pattern ->
            AttributeRow(
                label = stringResource(R.string.exercise_detail_pattern),
                value = pattern.label,
            )
            HorizontalDivider()
        }

        AttributeRow(
            label = stringResource(R.string.exercise_detail_rest),
            // Unset means "use the app default", shown as such rather than as a
            // dash: the user needs to know what will actually happen (N5). A stored
            // zero is the other state again, and reads as a word (N45).
            value = exercise.restSeconds?.let { restLabel(it) }
                ?: stringResource(
                    R.string.exercise_detail_rest_default,
                    restLabel(RestTimer.DEFAULT_SECONDS),
                ),
        )
        HorizontalDivider()

        AttributeRow(
            label = stringResource(R.string.exercise_detail_cue),
            value = exercise.techniqueNote ?: stringResource(R.string.exercise_detail_none),
        )
        HorizontalDivider()

        WeightUnitRow(exercise = exercise)

        WeightStepRow(exercise = exercise)
        HorizontalDivider()

        ExerciseHistorySection(
            history = history,
            // The exercise's own unit, else the app's, through the one helper every exercise-scoped display
            // uses (N64). Reading the split here is how the section got its unit wrong (B317).
            unit = exerciseWeightUnit(exercise.weightUnit),
            error = historyError,
        )
    }
}

/**
 * What this row takes from the head it hangs under (ROADMAP N95): the family's name and the muscle it
 * resolves to.
 *
 * One subject — what this row *is*, by virtue of where it is filed — and split out of [ExerciseDetails],
 * which is at the length this project allows. The secondary list lives there rather than here because it is
 * the same effective answer for both (N103): a row's own list when it names one, else its head's.
 */
@Composable
private fun FamilyRows(exercise: Exercise, headName: String?, ancestors: List<Exercise>) {
    // One emitting root, because two sibling `AttributeRow`s and their dividers are one block of content:
    // a composable that emits several siblings at its top level has no single anchor for them (N95's rows are
    // read together anyway, as the answer to "what is this filed under").
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Shown only when there is a head: a loose movement has no family to name rather than an empty row.
        headName?.let { name ->
            AttributeRow(
                label = stringResource(R.string.exercise_category_label),
                value = name,
                modifier = Modifier.testTag(TestTags.EXERCISE_DETAIL_CATEGORY),
            )
            HorizontalDivider()
        }

        AttributeRow(
            label = stringResource(R.string.exercise_detail_primary),
            // The **effective** muscle (N95, N103): its own when it states one, else its category's. The
            // resolver walks the chain rather than reading the immediate row, because a file is a place a
            // longer one can arrive. A row nothing states one for says so rather than inventing `Other`.
            value = exercise.effectivePrimaryMuscle(ancestors)?.label
                ?: stringResource(R.string.exercise_detail_none),
        )
        HorizontalDivider()
    }
}

/**
 * The edit form's working copy (ROADMAP N2, N5).
 *
 * The rest is held as raw text, not as an `Int?`: a half-typed value must not be
 * silently coerced into a rest the user did not type. Empty means "the app
 * default", a number — **zero included** — is the rest (N45), and only a negative
 * or unparseable value keeps Save disabled.
 */
private data class ExerciseDraft(
    val name: String,
    /**
     * What this row states for its taxonomy, each null for *unstated* (ROADMAP N103, N110).
     *
     * Every field is offered whatever the rows above state (N110), so a field left `null` here is one the row
     * *chooses* to inherit — and saving it writes nothing, which is what keeps one fact in one home.
     */
    val primaryMuscle: MuscleGroup? = null,
    /**
     * The secondary muscles this movement states, or empty to read its family's (ROADMAP N403).
     *
     * A set for the picking and not the storage shape: the write puts the list in taxonomy order, and
     * membership is the only question the chips ask.
     */
    val secondaryMuscles: Set<MuscleGroup> = emptySet(),
    val equipment: Equipment? = null,
    val movementPattern: MovementPattern? = null,
    val restText: String,
    val techniqueNote: String,
    /** The step as typed, in this draft's unit (ROADMAP N77). Empty means the unit's own. */
    val stepText: String = "",
    /** The three-way choice: null follows the app setting (ROADMAP N64). */
    val weightUnit: WeightUnit? = null,
    /** Whether the movement is loaded by the body (ROADMAP N219). */
    val isBodyweight: Boolean = false,
    /** Whether a set of the movement is held rather than counted (ROADMAP N220). */
    val isTimed: Boolean = false,
    /** This movement's own answer to *Done*, or null to follow the app setting (ROADMAP N235). */
    val progressionMode: ProgressionMode? = null,
    /**
     * The unit in force when the form opened, carried because a draft cannot read the ambient.
     *
     * It is what the step's text is parsed and shown in when the exercise has no unit of its own, so
     * a form opened in pounds reads and writes pounds (N77).
     */
    val appUnit: WeightUnit = WeightUnit.KILOGRAMS,
    /**
     * The head this exercise is filed under, or null (ROADMAP N95).
     *
     * Part of the draft so *move to category* is an ordinary save: the field leaves with the rest of the
     * form, and a cancellation takes the move back with everything else it would have changed.
     */
    val parentId: String? = null,
) {
    val restSeconds: Int? get() = restText.trim().ifEmpty { null }?.toIntOrNull()

    /** The unit this draft's numbers are typed in: its own choice, or the app's (N64). */
    val unit: WeightUnit get() = weightUnit ?: appUnit

    /** The step the field states, in grams, or null when it states none (N77). */
    val stepGrams: Long? get() = stepText.trim().ifEmpty { null }?.let { Weight.parse(it, unit) }

    /**
     * The step text as it reads in [next], when the unit changes (ROADMAP B66).
     *
     * The step is a load in grams and the text is only how it is read, so the number travels: 5 typed
     * in kilograms becomes the same load in pounds rather than a different one. The field shows a tenth
     * of the unit, so the re-expression is rounded to that — 5 kg reads as 11 lb and stores 4990 g,
     * which both units still display as the same step. Blank stays blank, since that is the unit's own
     * step and needs no carrying, and an unparseable text is kept as typed rather than replaced by
     * "empty", which would hide the field's own error.
     */
    fun stepTextIn(next: WeightUnit): String {
        val grams = stepText.takeIf { it.isNotBlank() }?.let { stepGrams }
        return grams?.let { Weight.format(it, next) } ?: stepText
    }

    /**
     * A step of zero is refused rather than stored: it is not a small step but no step, and the
     * warm-up ramp divides by it (N77). Blank is the unit's own, which is a real answer.
     */
    val stepIsValid: Boolean get() = stepText.isBlank() || (stepGrams ?: 0L) > 0L

    val restIsValid: Boolean
        get() {
            if (restText.isBlank()) return true
            val seconds = restSeconds ?: return false
            return seconds in RestTimer.MIN_PRESCRIBED_SECONDS..RestTimer.MAX_PRESCRIBED_SECONDS
        }

    val canSave: Boolean get() = name.isNotBlank() && restIsValid && stepIsValid

    /**
     * This draft with a new primary muscle, whose own pick leaves the secondary list (ROADMAP N403).
     *
     * The chips are drawn minus the primary, so a pick left in the list would be selected with no chip to
     * show it — the one state the form could display and the save would drop.
     */
    fun withPrimary(muscle: MuscleGroup?): ExerciseDraft =
        copy(primaryMuscle = muscle, secondaryMuscles = secondaryMuscles - setOfNotNull(muscle))

    fun toEdit(): ExerciseEdit = ExerciseEdit(
        name = name.trim(),
        primaryMuscle = primaryMuscle,
        // The set travels as the list the write orders; the primary is filtered at the write (N403).
        secondaryMuscles = secondaryMuscles.toList(),
        equipment = equipment,
        movementPattern = movementPattern,
        restSeconds = restSeconds,
        techniqueNote = techniqueNote.trim().ifEmpty { null },
        stepGrams = stepGrams,
        weightUnit = weightUnit,
        isBodyweight = isBodyweight,
        isTimed = isTimed,
        progressionMode = progressionMode,
        parentId = parentId,
    )
}

/**
 * The edit form's draft across a rotation (B349): the form's open flag lives in the ViewModel, so the
 * values it holds must not be a plain `remember`.
 */
private val ExerciseDraftSaver = mapSaver(
    save = { draft ->
        mapOf(
            "name" to draft.name,
            "primary" to draft.primaryMuscle?.name,
            // A list, because the bundle holds one answer per row: the names, in pick order (N403).
            "secondary" to ArrayList(draft.secondaryMuscles.map { it.name }),
            "equipment" to draft.equipment?.name,
            "pattern" to draft.movementPattern?.name,
            "rest" to draft.restText,
            "note" to draft.techniqueNote,
            "step" to draft.stepText,
            "unit" to draft.weightUnit?.name,
            "bodyweight" to draft.isBodyweight,
            "timed" to draft.isTimed,
            "progression" to draft.progressionMode?.name,
            "appUnit" to draft.appUnit.name,
            "parent" to draft.parentId,
        )
    },
    restore = { values ->
        ExerciseDraft(
            name = values["name"] as? String ?: "",
            primaryMuscle = (values["primary"] as? String)?.let { MuscleGroup.valueOf(it) },
            secondaryMuscles = (values["secondary"] as? List<*>)
                ?.mapNotNull { (it as? String)?.let { name -> MuscleGroup.valueOf(name) } }
                ?.toSet()
                .orEmpty(),
            equipment = (values["equipment"] as? String)?.let { Equipment.valueOf(it) },
            movementPattern = (values["pattern"] as? String)?.let { MovementPattern.valueOf(it) },
            restText = values["rest"] as? String ?: "",
            techniqueNote = values["note"] as? String ?: "",
            stepText = values["step"] as? String ?: "",
            weightUnit = (values["unit"] as? String)?.let { WeightUnit.valueOf(it) },
            isBodyweight = values["bodyweight"] as? Boolean ?: false,
            isTimed = values["timed"] as? Boolean ?: false,
            progressionMode = (values["progression"] as? String)?.let { ProgressionMode.valueOf(it) },
            appUnit = (values["appUnit"] as? String)?.let { WeightUnit.valueOf(it) } ?: WeightUnit.KILOGRAMS,
            parentId = values["parent"] as? String,
        )
    },
)

private fun Exercise.toDraft(appUnit: WeightUnit) = ExerciseDraft(
    name = name,
    primaryMuscle = primaryMuscle,
    // The row's **own** list, empty for *unstated* (N403): the family's is what the inherit chip states,
    // and copying it here would turn an inheritance into an edit.
    secondaryMuscles = secondaryMuscles.toSet(),
    equipment = equipment,
    movementPattern = movementPattern,
    restText = restSeconds?.toString().orEmpty(),
    techniqueNote = techniqueNote.orEmpty(),
    // Shown in the unit it is parsed in, which is this exercise's own where it has one (N77).
    stepText = stepGrams?.let { Weight.format(it, weightUnit ?: appUnit) }.orEmpty(),
    weightUnit = weightUnit,
    isBodyweight = isBodyweight,
    isTimed = isTimed,
    progressionMode = progressionMode,
    appUnit = appUnit,
    parentId = parentId,
)

/**
 * The edit form behind the detail screen (ROADMAP N2, N5).
 *
 * The draft lives here rather than in the ViewModel: these are transient field
 * values, and keeping them local means a recomposition caused by an incoming
 * error cannot discard what the user typed.
 */
@Composable
private fun ExerciseEditForm(
    exercise: Exercise,
    error: DataError?,
    /** The heads this row may be filed under (ROADMAP N95); empty for a category, which is top level. */
    categoryOptions: List<Exercise>,
    /** The rows above this one, nearest first (ROADMAP N103): a field they state is not offered here. */
    ancestors: List<Exercise>,
    onCancel: () -> Unit,
    onSave: (ExerciseEdit) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keys on the exercise id so switching to another exercise resets the draft
    // rather than carrying the previous one's values over.
    val appUnit = LocalWeightUnit.current
    var draft by rememberSaveable(exercise.id, stateSaver = ExerciseDraftSaver) {
        mutableStateOf(exercise.toDraft(appUnit))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ExerciseEditFields(
            draft = draft,
            onDraftChange = { draft = it },
            ancestors = ancestors,
            categoryOptions = categoryOptions.takeIf { exercise.rowKind == RowKind.MOVEMENT },
        )
        ExercisePrescriptionFields(
            draft = draft,
            onDraftChange = { draft = it },
            isMovement = exercise.rowKind == RowKind.MOVEMENT,
        )

        error?.let { failure ->
            Text(
                text = dataErrorMessage(failure),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        ExerciseEditActions(
            // A name is required; everything else may stay unset, and a rest that
            // was typed but does not parse keeps Save disabled rather than being
            // rounded to a number the user did not enter.
            saveEnabled = draft.canSave,
            onCancel = onCancel,
            onSave = { onSave(draft.toEdit()) },
        )
    }
}

/**
 * Which category this movement is filed under (ROADMAP N95, N110).
 *
 * The same labelled dropdown the taxonomy fields use, over the library's **categories** with a null first:
 * moving a row is *one field of the row*, and the shape's whole point is that keeping the taxonomy honest is
 * cheap. Only a category is offered, because a movement is nobody's head — so the field reads back the family
 * the row actually belongs to instead of falling through to the null label. *Not filed under anything* is an
 * explicit choice rather than an empty state, because a loose custom movement is a real place to be.
 */
@Composable
private fun CategoryPicker(
    selectedId: String?,
    options: List<Exercise>,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val none = stringResource(R.string.exercise_category_none)
    val optionIds: List<String?> = listOf(null) + options.map { it.id }
    AttributeSelector<String?>(
        label = stringResource(R.string.exercise_category_label),
        selected = selectedId,
        options = optionIds,
        optionLabel = { id -> options.firstOrNull { it.id == id }?.name ?: none },
        // A test reaches a head by its id rather than by its name, the rule the enum options follow (B71).
        optionTag = { id -> id?.let { TestTags.exerciseCategoryOption(it) } },
        testTag = TestTags.EXERCISE_EDIT_CATEGORY,
        onSelect = onSelect,
        modifier = modifier,
    )
}

/**
 * The identity attributes — name and taxonomy (ROADMAP N2, N103, N110).
 *
 * **Every field is offered, always** (N110). Suppressing the ones a row above supplies was N103's rule while
 * a head outranked its children; under own-if-stated a movement is allowed to disagree with its family — the
 * lunge family has no single primary, so *Walking Lunge* states GLUTES while *Bulgarian Split Squat* states
 * QUADS — and a picker that cannot offer the field cannot express that.
 *
 * *Not stated* therefore has to say **what it resolves to**, or the inherited value is invisible: the option
 * reads "Inherited · Adductors" when the family supplies one (N414), so it cannot be mistaken for a second
 * Adductors choice, and is plain "None" when nothing does. Equipment is the exception (N110) — a family spans
 * equipment, so it is only ever the row's own.
 */
@Composable
private fun ExerciseEditFields(
    draft: ExerciseDraft,
    onDraftChange: (ExerciseDraft) -> Unit,
    /** The rows above this one, nearest first: whichever of them states a field owns it (N103). */
    ancestors: List<Exercise>,
    modifier: Modifier = Modifier,
    /** The categories this row may be filed under, or null where it has nowhere to be filed (N95). */
    categoryOptions: List<Exercise>? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = draft.name,
            onValueChange = { onDraftChange(draft.copy(name = it)) },
            modifier = Modifier.fillMaxWidth().testTag(TestTags.EXERCISE_EDIT_NAME),
            singleLine = true,
            label = { Text(stringResource(R.string.exercise_name_label)) },
        )

        // Only a movement has somewhere to be filed: a category sits at the top level, because the shape is
        // one rule deep and a category under a category would be a second (N95, N110).
        categoryOptions?.let { options ->
            CategoryPicker(
                selectedId = draft.parentId,
                options = options,
                onSelect = { onDraftChange(draft.copy(parentId = it)) },
            )
        }

        // *Not stated* is a real answer for all of them (N103): it is what a row means when it reads the
        // category above it. The label says which value that is, so the default is visible in the menu rather
        // than only on the read view behind it.
        val notStated = stringResource(R.string.exercise_detail_none)
        val primaryNotStated = ancestors.firstOrNull { it.primaryMuscle != null }?.primaryMuscle
            ?.let { stringResource(R.string.exercise_detail_not_stated_inherits, it.label) }
            ?: notStated
        val patternNotStated = ancestors.firstOrNull { it.movementPattern != null }?.movementPattern
            ?.let { stringResource(R.string.exercise_detail_not_stated_inherits, it.label) }
            ?: notStated

        AttributeSelector(
            label = stringResource(R.string.exercise_detail_primary),
            selected = draft.primaryMuscle,
            // Every muscle the taxonomy has is offered here; the schema's own list is the source
            // (N105 dropped the retired `BACK`, so there is no value to withhold).
            options = listOf<MuscleGroup?>(null) + MuscleGroup.entries,
            optionLabel = { it?.label ?: primaryNotStated },
            testTag = TestTags.Muscle.FIELD,
            onSelect = { onDraftChange(draft.withPrimary(it)) },
            // Tagged by the enum's name rather than its label, so a test names the group and not the
            // English word for it (B71); the inherited option's changing label has its own tag (N414).
            optionTag = { group -> group?.name?.let(TestTags.Muscle::option) ?: TestTags.Muscle.PRIMARY_INHERIT },
        )

        // The one list-valued field: empty is *not stated* and reads the nearest row above that names one
        // (N403). Its chip says which row that is, so the answer being inherited is visible in the form
        // rather than only on the read view behind it.
        SecondaryMusclesField(
            selected = draft.secondaryMuscles,
            primary = draft.primaryMuscle,
            ancestors = ancestors,
            onSelect = { muscles -> onDraftChange(draft.copy(secondaryMuscles = muscles)) },
        )

        AttributeSelector(
            label = stringResource(R.string.exercise_detail_equipment),
            selected = draft.equipment,
            options = listOf<Equipment?>(null) + Equipment.entries,
            optionLabel = { it?.label ?: notStated },
            testTag = TestTags.EXERCISE_EDIT_EQUIPMENT,
            onSelect = { onDraftChange(draft.copy(equipment = it)) },
        )

        AttributeSelector(
            label = stringResource(R.string.exercise_detail_pattern),
            selected = draft.movementPattern,
            options = listOf<MovementPattern?>(null) + MovementPattern.entries,
            optionLabel = { it?.label ?: patternNotStated },
            testTag = TestTags.EXERCISE_EDIT_PATTERN,
            onSelect = { onDraftChange(draft.copy(movementPattern = it)) },
        )
    }
}

/**
 * The prescription attributes — rest and the technique cue (ROADMAP N5).
 *
 * Separate from the identity fields because they are a different kind of fact:
 * the identity says *what* the movement is, this says *how* to do it.
 */
@Composable
private fun ExercisePrescriptionFields(
    draft: ExerciseDraft,
    onDraftChange: (ExerciseDraft) -> Unit,
    modifier: Modifier = Modifier,
    /** False for a category, which is never logged and so never answers Done (ROADMAP N235). */
    isMovement: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // What a set of this movement means, offered once per movement rather than per set (N219, N220, N235).
        MovementBehaviourFields(
            isBodyweight = draft.isBodyweight,
            onBodyweightChange = { onDraftChange(draft.copy(isBodyweight = it)) },
            isTimed = draft.isTimed,
            onTimedChange = { onDraftChange(draft.copy(isTimed = it)) },
            progressionMode = draft.progressionMode,
            onProgressionModeChange = { onDraftChange(draft.copy(progressionMode = it)) },
            isMovement = isMovement,
        )

        OutlinedTextField(
            value = draft.restText,
            onValueChange = { onDraftChange(draft.copy(restText = it)) },
            modifier = Modifier.fillMaxWidth().testTag(TestTags.EXERCISE_EDIT_REST),
            singleLine = true,
            label = { Text(stringResource(R.string.exercise_detail_rest)) },
            supportingText = { Text(stringResource(R.string.rest_edit_hint)) },
            isError = draft.restText.isNotBlank() && !draft.restIsValid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )

        OutlinedTextField(
            value = draft.techniqueNote,
            onValueChange = { onDraftChange(draft.copy(techniqueNote = it)) },
            modifier = Modifier.fillMaxWidth().testTag(TestTags.EXERCISE_EDIT_CUE),
            label = { Text(stringResource(R.string.exercise_detail_cue)) },
            minLines = 2,
        )

        WeightUnitChoice(
            selected = draft.weightUnit,
            // The step is a load in grams, so a unit change carries the number rather than
            // reinterpreting the text: "5" typed in kilograms would otherwise be read as 5 lb and
            // stored as 2.27 kg, silently changing what the lifter asked for (ROADMAP B66). Choosing
            // the app's own unit reads in the app's, which is the unit the draft carries for it.
            onSelect = {
                onDraftChange(draft.copy(weightUnit = it, stepText = draft.stepTextIn(it ?: draft.appUnit)))
            },
        )

        // Last, because the step is typed in the unit chosen just above it (N77). The hint names
        // what an empty field means, since "the unit's own" is a value rather than an absence.
        OutlinedTextField(
            value = draft.stepText,
            onValueChange = { onDraftChange(draft.copy(stepText = it)) },
            modifier = Modifier.fillMaxWidth().testTag(TestTags.EXERCISE_EDIT_STEP),
            singleLine = true,
            label = { Text(stringResource(R.string.exercise_detail_weight_step)) },
            supportingText = {
                Text(
                    stringResource(
                        R.string.exercise_step_edit_hint,
                        Weight.format(Weight.stepGrams(draft.unit), draft.unit),
                        draft.unit.label(),
                    ),
                )
            },
            isError = draft.stepText.isNotBlank() && !draft.stepIsValid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
    }
}

/**
 * This exercise's own display unit, or the app's (ROADMAP N64).
 *
 * Three chips rather than two, because null is a real answer here — "follow the app" — and a
 * two-way control would have to express it as one of the two units, which is what an override is
 * not. Same shape the settings screen's own unit control uses.
 */
private fun WeightUnit.editChipTag(): String = when (this) {
    WeightUnit.KILOGRAMS -> TestTags.EXERCISE_EDIT_WEIGHT_UNIT_KG
    WeightUnit.POUNDS -> TestTags.EXERCISE_EDIT_WEIGHT_UNIT_LB
}

@Composable
private fun WeightUnitChoice(
    selected: WeightUnit?,
    onSelect: (WeightUnit?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.exercise_detail_weight_unit),
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppFilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = stringResource(
                    R.string.exercise_detail_weight_unit_default,
                    LocalWeightUnit.current.label(),
                ),
                testTag = TestTags.EXERCISE_EDIT_WEIGHT_UNIT_DEFAULT,
            )
            WeightUnit.entries.forEach { unit ->
                AppFilterChip(
                    selected = selected == unit,
                    onClick = { onSelect(unit) },
                    label = unit.label(),
                    testTag = unit.editChipTag(),
                )
            }
        }
    }
}

@Composable
private fun ExerciseEditActions(
    saveEnabled: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
    ) {
        AppTextButton(
            onClick = onCancel,
            modifier = Modifier.testTag(TestTags.EXERCISE_EDIT_CANCEL),
        ) {
            Text(stringResource(R.string.action_cancel))
        }
        Button(
            onClick = onSave,
            enabled = saveEnabled,
            modifier = Modifier.testTag(TestTags.EXERCISE_EDIT_SAVE),
        ) {
            Text(stringResource(R.string.action_save))
        }
    }
}

/**
 * A labelled dropdown over one enum's values.
 *
 * A `DropdownMenu` behind a button rather than an exposed-dropdown text field:
 * the value is always one of a fixed set, so there is nothing to type, and the
 * button's label reads the current choice to a screen reader without extra work.
 */
@Composable
private fun <T> AttributeSelector(
    label: String,
    selected: T,
    options: List<T>,
    optionLabel: (T) -> String,
    testTag: String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    /**
     * How each option is tagged, so a test reaches it by identity rather than by its English label
     * (ROADMAP B71).
     *
     * The labels are enum literals today — localization is parked (P5.4) — which is exactly why the
     * repo's rule is to address controls by a tag: a translated label would silently break a test, and
     * the choice would read as a missing option.
     */
    optionTag: (T) -> String? = { null },
) {
    var open by remember { mutableStateOf(false) }

    // Boxed so the menu anchors to its button: a composable emitting two siblings
    // at the top level has no defined anchor for the popup.
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier.fillMaxWidth().testTag(testTag),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text = optionLabel(selected), style = MaterialTheme.typography.bodyLarge)
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                val tag = optionTag(option)
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        open = false
                        onSelect(option)
                    },
                    modifier = if (tag == null) Modifier else Modifier.testTag(tag),
                )
            }
        }
    }
}

@Composable
private fun AttributeRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun ExerciseDetailScreenPreview() {
    AndroidAppTheme {
        ExerciseDetailScreen(
            state = ExerciseDetailUiState(
                isLoading = false,
                exercise = Exercise(
                    id = "back-squat",
                    name = "Back Squat",
                    primaryMuscle = MuscleGroup.QUADS,
                    secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.CORE),
                    equipment = Equipment.BARBELL,
                    movementPattern = MovementPattern.SQUAT,
                ),
            ),
            onBack = {},
            onOpenTrends = {},
            onEdit = {},
            onCancelEdit = {},
            onSave = { _ -> },
            onMerge = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExerciseDetailEditPreview() {
    AndroidAppTheme {
        ExerciseDetailScreen(
            state = ExerciseDetailUiState(
                isLoading = false,
                isEditing = true,
                exercise = Exercise(
                    id = "custom-1",
                    name = "Sled Push",
                    primaryMuscle = MuscleGroup.OTHER,
                    equipment = Equipment.OTHER,
                    movementPattern = MovementPattern.OTHER,
                ),
            ),
            onBack = {},
            onOpenTrends = {},
            onEdit = {},
            onCancelEdit = {},
            onSave = { _ -> },
            onMerge = {},
        )
    }
}
