package com.example.androidapp.ui.templates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.domain.Load
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSet
import com.example.androidapp.domain.model.isAnchoredAt
import com.example.androidapp.domain.model.runAt
import com.example.androidapp.domain.model.rungLoadAt
import com.example.androidapp.domain.repository.TemplateSetEdit
import com.example.androidapp.ui.components.TemplateSetDialog
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.components.WriteOutcome
import com.example.androidapp.ui.components.exerciseWeightUnit
import com.example.androidapp.ui.components.label
import com.example.androidapp.ui.components.setNumbers
import com.example.androidapp.ui.components.summary
import com.example.androidapp.ui.components.warmUpActionFor

// One planned exercise in the template editor (ROADMAP N3, N14, N81, N91): its folded row, the sets it
// holds, the dialog that edits one, and the plan fields it writes.
/**
 * One exercise in the editor: its row, and — until the row is folded — the plan's sets, the rest and cue
 * the plan prescribes, and the button that adds another set (ROADMAP N14, N81, N91).
 *
 * **Folded until opened** (N91): a plan of five exercises used to be a long scroll of controls with the
 * names — the thing the screen is scanned by — lost among them, so the row is now the whole of a block
 * until its name is tapped. The state is the list's rather than this composable's, because a rotation has
 * to put back every block the lifter opened and the list is where the whole of that answer lives.
 *
 * The sets are lines in the block rather than a count behind a tap (N81): the plan is what this screen is
 * for, and the dialog that held it made reading it a gesture. The one panel that still opens — a set's
 * targets — keeps its state here rather than in the screen, the shape the exercise section in a workout
 * uses: the state that says "this panel is open" belongs next to the row that opens it.
 */
@Composable
internal fun TemplateExerciseBlock(
    exercise: TemplateExercise,
    /** The app's own answer to Done, which this movement may override (ROADMAP N235). */
    appProgressionMode: ProgressionMode,
    position: Int,
    isFirst: Boolean,
    isLast: Boolean,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onOpenExercise: () -> Unit,
    /** Opens the replace sheet for this row (ROADMAP N378). */
    onReplace: () -> Unit,
    /** The last planned-set write's answer, so the editor closes on success only (B284). */
    setSaveOutcome: WriteOutcome<String>?,
    onDismissSetSave: () -> Unit,
    onAddSet: (TemplateSetEdit) -> Unit,
    /** Writes the copy *Add set* makes, with no editor to answer (N46). */
    onAppendSet: (TemplateSetEdit) -> Unit,
    onUpdateSet: (String, TemplateSetEdit) -> Unit,
    onRemoveSet: (String) -> Unit,
    onSavePlan: (Int?, String?, Int?, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    /** The planned set the auto note's Edit opens, or null (ROADMAP N405). */
    focusSetId: String? = null,
    onToggleSuperset: (() -> Unit)? = null,
    /** Adds a ramp rounded to the unit's step (ROADMAP N64), or null when there is none. */
    onAddWarmUpSets: ((Long) -> Unit)? = null,
    supersetLabels: Map<String, String> = emptyMap(),
) {
    // This exercise's display unit, resolved once: every load it names reads in it (ROADMAP N64).
    val unit = exerciseWeightUnit(exercise.weightUnit)
    // The dialog that is open: a set's id, [ADDING_SET_ID] for a new one, or null for none — one saveable value
    // rather than two flags that could disagree. It closes on the write's answer, not on the tap (B284): a
    // refusal — a rung boundary, a load the plan refuses — keeps the dialog and the values the lifter typed.
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    // The note's Edit names the set it moved (N405), so its editor opens on arrival.
    OpenFocusedSet(focusSetId, exercise.sets) { open = it }
    val edited = exercise.sets.firstOrNull { it.id == open }
    val dismissSave by rememberUpdatedState(onDismissSetSave)
    LaunchedEffect(setSaveOutcome) {
        if (open != null && setSaveOutcome == WriteOutcome.Written(open)) {
            open = null
            dismissSave()
        }
    }

    Column(modifier = modifier) {
        TemplateExerciseRow(
            exercise = exercise,
            position = position,
            isFirst = isFirst,
            isLast = isLast,
            isExpanded = isExpanded,
            onToggle = onToggle,
            onMoveUp = onMoveUp,
            onMoveDown = onMoveDown,
            onRemove = onRemove,
            onOpenExercise = onOpenExercise,
            onReplace = onReplace,
            onToggleSuperset = onToggleSuperset,
            addWarmUps = warmUpActionFor(exercise, unit, onAddWarmUpSets),
            supersetLabels = supersetLabels,
        )
        // Everything below the row folds together (N91): the sets, the control that adds one, and the
        // plan's own fields.
        if (isExpanded) {
            PlannedSets(
                exerciseId = exercise.id,
                sets = exercise.sets,
                unit = unit,
                onEdit = { open = it.id },
                onRemove = onRemoveSet,
            )
            // *Add set* writes the copy on the tap (N46): the new row is edited by tapping it, which is the
            // same door every planned set already has. With nothing to copy — an exercise's first set —
            // there is no number to start it from, so that one is still authored in the dialog.
            AddSetButton(
                exerciseId = exercise.id,
                onClick = {
                    val last = exercise.sets.lastOrNull()
                    if (last == null) open = ADDING_SET_ID else onAppendSet(last.appendedCopy(exercise.isTimed))
                },
            )
            ExercisePlanFields(exercise, appProgressionMode, onSavePlan)
        }
    }

    if (open != null) {
        TemplateSetEditor(
            exercise = exercise,
            edited = edited,
            unit = unit,
            onDismiss = { open = null },
            onSave = { edit ->
                // No close here (B284): the block's effect above closes on a written set.
                if (edited == null) onAddSet(edit) else onUpdateSet(edited.id, edit)
            },
        )
    }
}

/**
 * Opens the planned set the auto note's Edit named (ROADMAP N405).
 *
 * **Once**: a lifter who closes the editor must not have the next state change reopen it, so a saved flag
 * makes the hand-off single-shot. The block that holds the set claims the id; every other block ignores it,
 * which is what lets the screen hand the same id to the whole list.
 *
 * **Keyed on the list as well as the id**: the screen reads its plan before it draws a block, but the
 * hand-off must not depend on that order — a set that arrives under the same id after the entry (a reload,
 * a restored version) is still the one the note opened, and the applied flag keeps it from reopening what
 * the lifter closed.
 *
 * Its own composable because the block is at the length this project allows, and this rule reads on its own.
 */
@Composable
private fun OpenFocusedSet(
    focusSetId: String?,
    sets: List<TemplateSet>,
    onOpen: (String) -> Unit,
) {
    val openSet by rememberUpdatedState(onOpen)
    var applied by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(focusSetId, sets) {
        val id = focusSetId ?: return@LaunchedEffect
        if (!applied && sets.any { it.id == id }) {
            openSet(id)
            applied = true
        }
    }
}

/**
 * The block's foot: the action that adds another planned set (N81).
 *
 * Split out when the second row of fields and the button pushed [TemplateExerciseBlock] past the length
 * this project allows, and it is the piece that reads on its own — the label, the tag, and the shape,
 * which is the workout's *Log set* (N59): full width, and under the values it does not write.
 *
 * With a set to copy the tap **is** the write (N46): the block hands it the last row's targets, so a
 * repeated set is one tap and the copy is edited in the list rather than in a dialog first.
 */
@Composable
internal fun AddSetButton(exerciseId: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(TestTags.templatePlanAdd(exerciseId)),
    ) {
        Text(stringResource(R.string.template_plan_add))
    }
}

/**
 * The dialog that edits one planned set, or authors an exercise's first (ROADMAP N14, N46).
 *
 * Split out of the block when N64's unit pushed it over the length this project allows, and it is
 * the piece that reads on its own: what a new set starts from, and what a save reports.
 *
 * A set added to a plan that already has one does not open this: *Add set* writes the last set's copy
 * directly, and that row is edited here afterwards. This is the door for an existing row, and for the
 * first row of an exercise, which has no earlier set to copy.
 */
@Composable
internal fun TemplateSetEditor(
    exercise: TemplateExercise,
    edited: TemplateSet?,
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onSave: (TemplateSetEdit) -> Unit,
) {
    // The position this row holds, or would hold when it is being added (which appends), because the
    // rung question is about a place in the plan rather than about a role on its own (ROADMAP N79, B64).
    val position = edited
        ?.let { set -> exercise.sets.indexOfFirst { it.id == set.id } }
        ?: exercise.sets.size

    // Whether this position **opens** the run it would be part of, which is the only place a run's value is
    // written (ROADMAP N79, B120, B121). Neither "is a drop allowed here", which is true of every rung
    // (B120), nor "is this row being added", which says nothing about a row that already exists and is being
    // changed into one (B121).
    //
    // A row that is already a rung is answered by `runAt`. One that is not — an ordinary set being turned
    // into a drop, or a row that does not exist yet — opens its run exactly when the row above is not a drop
    // rung, because a drop placed under one continues that run and inherits its value rather than naming a
    // second.
    val above = exercise.sets.getOrNull(position - 1)
    val opensItsRun = exercise.sets.runAt(position)?.rung == 1 ||
        (exercise.sets.getOrNull(position)?.role?.isRung != true && above?.role != SetType.DROP)

    TemplateSetDialog(
        unit = unit,
        // The step a target's ± pair takes is this exercise's own, exactly as its ramp's is
        // (ROADMAP N77, N111), so the plan is authored in the numbers the machine actually jumps.
        stepGrams = exercise.stepGrams,
        // The plan answers whether a rung may be chosen here, by the same rule the write boundary
        // holds: a run is contiguous, so its anchor is the set above the run's first row and that set
        // has to stand on its own — never a warm-up and never another kind of rung. A held movement
        // records seconds and no reps, so a role whose meaning is its rep count is not offered either
        // (N79, N220): the session could not log it.
        // The same role fallback the session and the Add-set copy read (N79, N220, N329): a held movement
        // records seconds and no reps, so a rep-stated role is not offered there.
        offers = { role ->
            exercise.sets.isAnchoredAt(position, role) && role.armedFor(exercise.isTimed) == role
        },
        holdsTheRunValue = opensItsRun,
        // An edited row opens on its own targets. The only add that reaches this dialog is an exercise's
        // **first** set (the block writes every later one as a copy), so there is nothing to prefill from
        // and a blank row is the honest starting point.
        initial = edited?.let { it.toEdit() } ?: TemplateSetEdit(),
        isNew = edited == null,
        saveKey = edited?.id ?: ADDING_SET_ID,
        onDismiss = onDismiss,
        onSave = onSave,
    )
}

/**
 * The plan's sets, as lines in the block (ROADMAP N14, N81).
 *
 * This was a dialog behind *Planned sets · 3*: the count without the plan, and every load, role and
 * rung behind a tap. The lines are the screen's own content now, and each is still the way into that
 * set's targets and the place its delete lives. An exercise with no sets keeps the sentence the dialog
 * carried, because "add your first one" is still the next thing to do and the button below says how.
 */
@Composable
internal fun PlannedSets(
    /** This block's exercise, so the empty note is tagged per row rather than once for the screen (B76). */
    exerciseId: String,
    sets: List<TemplateSet>,
    unit: WeightUnit,
    onEdit: (TemplateSet) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        if (sets.isEmpty()) {
            Text(
                text = stringResource(R.string.template_plan_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .testTag(TestTags.templatePlanEmpty(exerciseId)),
            )
        }
        // Numbered by the rule every list of sets numbers by, so the plan's ramp does not push its
        // working sets to 5, 6, 7 (N112).
        val numbers = sets.setNumbers { it.role }
        sets.forEachIndexed { index, set ->
            PlanSetRow(
                number = numbers[index],
                set = set,
                unit = unit,
                // A rung has no weight written down, so the row states what it derives from its anchor
                // rather than leaving the reader to do the arithmetic (N79).
                rungLoad = sets.rungLoadAt(index),
                holdsTheRunValue = sets.runAt(index)?.rung == 1,
                onEdit = { onEdit(set) },
                onDelete = { onRemove(set.id) },
            )
        }
    }
}

/**
 * One planned set as a line: its number and role, what it loads and asks for, and its delete
 * (N14, N79, N112).
 *
 * Moved out of the plan dialog and into the block by N81, unchanged but for the padding: the dialog
 * supplied it, the block does now. Its two tags are per set, because a plan of a working set and two
 * rungs is three rows on one screen. A **warm-up has no number** (N112), so its line reads its role
 * alone — and its delete names the role rather than a number nobody can see.
 */
@Composable
private fun PlanSetRow(
    /** The set's place among the sets that stand on their own, or null for a warm-up (N112). */
    number: Int?,
    set: TemplateSet,
    unit: WeightUnit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    /** What a rung loads, derived from its anchor, or null (ROADMAP N79). */
    rungLoad: Load? = null,
    /** True on the rung that holds the run's value, which is the one worth naming it on (N79). */
    holdsTheRunValue: Boolean = false,
) {
    // One action, two signs (N406): the row's own tap is named with the words the button uses, so neither
    // door is the unlabelled one. A warm-up names its role instead of a number it does not show (N112).
    val editLabel = number?.let { stringResource(R.string.template_plan_edit, it) }
        ?: stringResource(R.string.template_plan_edit_unnumbered, set.role.label)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag(TestTags.templatePlanSet(set.id))
            .clickable(onClickLabel = editLabel, onClick = onEdit),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                // A warm-up reads its role alone, because it has no number to lead with (N112).
                text = number?.let { stringResource(R.string.template_plan_set, it, set.role.label) }
                    ?: stringResource(R.string.template_plan_set_unnumbered, set.role.label),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = set.summary(unit, rungLoad, holdsTheRunValue),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // The visible door (N406): the row is editable, and before this its only control was the bin.
        IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag(TestTags.templatePlanEdit(set.id)),
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = editLabel,
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag(TestTags.templatePlanRemove(set.id)),
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                // Names the row the way the row reads: by number, or by role where it has none (N112).
                contentDescription = number?.let {
                    stringResource(R.string.template_plan_remove, it)
                } ?: stringResource(R.string.template_plan_remove_unnumbered, set.role.label),
            )
        }
    }
}

/**
 * One planned set as the editor's write takes it (ROADMAP N14, N79).
 *
 * Every field the row can carry has to travel, because `updateSet` overwrites the planned set whole:
 * dropping one here silently erases what the plan stored. `dropValueGrams` is the one that bit — the
 * dialog is the only place a run's value is authored, so a row reopened without it showed an empty
 * field, disabled Save (B61), and read as a number the app had lost.
 */
private fun TemplateSet.toEdit() = TemplateSetEdit(
    role = role,
    targetWeightGrams = targetWeightGrams,
    targetAssistanceGrams = targetAssistanceGrams,
    targetRepsMin = targetRepsMin,
    targetRepsMax = targetRepsMax,
    targetRepsCurrent = targetRepsCurrent,
    dropValueGrams = dropValueGrams,
    // The hold travels too (N242): leaving it out opened a held row on an empty field, and the save that
    // followed cleared the number the plan stored.
    targetDurationSeconds = targetDurationSeconds,
    note = note,
)

/**
 * The set *Add set* writes: the last planned set again (N46).
 *
 * A write rather than a second dialog, because a set is nearly always the one before it again; the row it
 * makes is edited the way every planned set is, by tapping it. **The run's value is not copied**: it belongs
 * to the run's first rung and the rest inherit it (N79), so a copy of the rung that holds it would be refused
 * by the write boundary as a second value on one run. The role travels with it, which is what lets a copy
 * continue a drop, cluster or partial-reps run rather than starting an ordinary set under it.
 */
private fun TemplateSet.appendedCopy(timed: Boolean): TemplateSetEdit = toEdit().copy(
    // A held movement cannot record a rep-stated role (N79, N220). A plan written before the picker knew
    // the movement's shape, or one that came from a document, can still carry one; the copy takes the same
    // fallback the session does rather than adding a second shape the write boundary would refuse.
    role = role.armedFor(timed),
    dropValueGrams = null,
)
