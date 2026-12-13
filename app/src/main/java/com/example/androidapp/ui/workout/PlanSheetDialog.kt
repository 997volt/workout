package com.example.androidapp.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.domain.DurationFormat
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.Rpe
import com.example.androidapp.ui.components.AppTextButton
import com.example.androidapp.ui.components.TestTags

/**
 * The exercise's remaining prescription, read-only (ROADMAP N402).
 *
 * A look, not an editor: the fields are the editor (N59), so this screen has nothing to accept and no way to
 * change a plan from inside a workout. It states the places still to come in the plan's own order — the same
 * numbers the fields will prefill when each set's turn arrives — with the exercise's one target RPE above
 * them (N59 makes that one number for the exercise, not one per set).
 *
 * A rung's row names what it takes off rather than a number where its anchor has not been lifted yet: the
 * sheet may be opened before the anchor exists, and a projection would be a claim to withdraw later.
 */
@Composable
internal fun PlanSheetDialog(row: SessionExerciseRow, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag(TestTags.EXERCISE_PLAN_SHEET),
        title = { Text(stringResource(R.string.plan_sheet_title, row.name)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.suggestion.targetRpeHalves?.let { halves ->
                    Text(
                        text = stringResource(R.string.plan_sheet_rpe, Rpe.format(halves)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (row.planRows.isEmpty()) {
                    Text(
                        text = stringResource(R.string.plan_sheet_empty),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                row.planRows.forEach { place ->
                    PlanSheetLine(place = place, rowId = row.id, unit = row.weightUnit)
                }
            }
        },
        confirmButton = {
            AppTextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(TestTags.EXERCISE_PLAN_SHEET_CLOSE),
            ) {
                Text(stringResource(R.string.action_close))
            }
        },
    )
}

/** One place: what it is, and what the field will hold when its turn comes. */
@Composable
private fun PlanSheetLine(place: PlanSheetRow, rowId: String, unit: WeightUnit) {
    val number = place.place
    Text(
        // A warm-up carries no number (N112), so its row states what it is rather than a place it does not
        // hold — the same blank the sets already logged show in the number column.
        text = if (number == null) {
            stringResource(R.string.plan_sheet_row_unnumbered, place.role.label, targetText(place.target, unit))
        } else {
            stringResource(R.string.plan_sheet_row, number, place.role.label, targetText(place.target, unit))
        },
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .testTag(TestTags.exercisePlanRow(rowId, place.position)),
    )
}

/**
 * The numbers one place asks for, in the exercise's own unit.
 *
 * A hold states its seconds (N242), and a weighted one its load too, the way its fields state both; a
 * counted set states its reps and its load; a rung whose anchor has not been lifted says what it takes
 * off rather than a weight (N79). **The load is both halves** (N15): an assisted movement states `-20 kg`
 * and never a `0 kg` beside it, because the help is the entire load.
 */
@Composable
private fun targetText(target: PlannedTarget, unit: WeightUnit): String {
    val unitLabel = stringResource(
        if (unit == WeightUnit.KILOGRAMS) R.string.suggestion_unit_kg else R.string.suggestion_unit_lb,
    )
    val weight = loadWithUnit(target.weightGrams, target.assistanceGrams, unit, unitLabel)
    val duration = target.durationSeconds?.let { DurationFormat.ofSeconds(it.toLong()) }
    return when {
        // A hold's number is the time, and a weighted hold's fields state a load beside it (N376).
        duration != null && weight.isEmpty() -> duration
        duration != null -> stringResource(R.string.suggestion_hold_at, duration, weight)
        // A rung carries no reps of its own: they are the same place's last performance, so the sheet
        // names the load and says what it comes off rather than inventing a count (N79).
        target.role?.isRung == true -> {
            if (weight.isEmpty()) {
                stringResource(R.string.plan_sheet_run_shape)
            } else {
                stringResource(R.string.plan_sheet_run_at, weight)
            }
        }

        weight.isEmpty() -> pluralStringResource(
            R.plurals.plan_sheet_reps,
            target.reps ?: 0,
            target.reps ?: 0,
        )

        else -> stringResource(
            R.string.suggestion_set_shape,
            target.reps ?: 0,
            weight,
        )
    }
}
