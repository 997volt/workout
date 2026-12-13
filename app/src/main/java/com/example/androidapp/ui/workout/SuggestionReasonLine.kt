package com.example.androidapp.ui.workout

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.domain.DurationFormat
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.Rpe

/**
 * Why the next set is shown these numbers (P3.17): what the lift did last time, and what the plan asks.
 *
 * A sentence, not a prescription: both halves are sources the prefill already read, and the line exists so
 * the lifter can tell a number remembered from a number planned. It is omitted when neither source speaks.
 *
 * Beside [WorkoutExerciseSection.kt]'s exercise block rather than inside it: that file is at the function
 * ceiling this project enforces, and the line is a self-contained sentence over [SuggestionReason].
 */
@Composable
internal fun SuggestionReasonLine(
    reason: SuggestionReason,
    unit: WeightUnit,
    modifier: Modifier = Modifier,
) {
    val unitLabel = stringResource(
        if (unit == WeightUnit.KILOGRAMS) R.string.suggestion_unit_kg else R.string.suggestion_unit_lb,
    )
    val parts = mutableListOf<String>()
    if (reason.lastReps != null || reason.lastDurationSeconds != null) {
        var last = reason.lastDurationSeconds?.let { seconds ->
            val duration = DurationFormat.ofSeconds(seconds.toLong())
            val weight = weightWithUnit(reason.lastWeightGrams, unit, unitLabel)
            if (weight.isEmpty()) {
                duration
            } else {
                stringResource(R.string.suggestion_hold_at, duration, weight)
            }
        } ?: stringResource(
            R.string.suggestion_set_shape,
            reason.lastReps ?: 0,
            weightWithUnit(reason.lastWeightGrams, unit, unitLabel),
        )
        reason.lastRpeHalves?.let { last += stringResource(R.string.suggestion_rpe, Rpe.format(it)) }
        parts += stringResource(R.string.suggestion_last_time, last)
    }
    if (reason.hasPlanNumbers() || reason.planDurationSeconds != null) {
        val weight = weightWithUnit(reason.planWeightGrams, unit, unitLabel)
        parts += stringResource(R.string.suggestion_plan, planReasonPart(reason, weight))
    }
    Text(
        text = parts.joinToString(stringResource(R.string.suggestion_separator)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 4.dp),
    )
}

/**
 * The plan's half of the reason line: its authored range where it wrote one, its current place otherwise.
 *
 * Split out so the line stays under the complexity ceiling. The range wins over the current place because
 * the field above already states the latter: a 5–10 set that a load step restarted at 5 used to read
 * "Plan 5 reps @ 102.5 kg", hiding the ceiling the lifter had just reached (B478).
 */
@Composable
private fun planReasonPart(reason: SuggestionReason, weight: String): String {
    val range = reason.repRange()
    val duration = reason.planDurationSeconds?.let { DurationFormat.ofSeconds(it.toLong()) }
    val plan = when {
        range != null && reason.planWeightGrams != null -> pluralStringResource(
            R.plurals.suggestion_rep_range_at,
            range.second,
            range.first,
            range.second,
            weight,
        )

        range != null -> pluralStringResource(
            R.plurals.suggestion_rep_range,
            range.second,
            range.first,
            range.second,
        )

        reason.planReps != null && reason.planWeightGrams != null -> pluralStringResource(
            R.plurals.suggestion_reps_at,
            reason.planReps,
            reason.planReps,
            weight,
        )

        reason.planReps != null -> pluralStringResource(
            R.plurals.suggestion_reps,
            reason.planReps,
            reason.planReps,
        )
        duration != null -> if (weight.isEmpty()) {
            duration
        } else {
            stringResource(R.string.suggestion_hold_at, duration, weight)
        }
        else -> weight
    }
    return appendRpe(plan, reason.planRpeHalves)
}

/** True when the plan names reps, a load or an effort; a hold's seconds are checked separately (N376). */
private fun SuggestionReason.hasPlanNumbers(): Boolean =
    planReps != null || planWeightGrams != null || planRpeHalves != null

/** The plan's authored range when both ends are set and differ, or null (B478). */
private fun SuggestionReason.repRange(): Pair<Int, Int>? =
    planRepsMin?.let { min -> planRepsMax?.takeIf { max -> min < max }?.let { max -> min to max } }

/**
 * Appends the plan's effort, or states it alone when it is the only thing the plan names (N376).
 *
 * The comma-prefixed form reads as a continuation; a plan that names only its RPE has nothing to continue.
 */
@Composable
private fun appendRpe(plan: String, rpeHalves: Int?): String {
    val rpe = rpeHalves?.let { Rpe.format(it) }
    return when {
        rpe == null -> plan
        plan.isEmpty() -> stringResource(R.string.suggestion_rpe_only, rpe)
        else -> plan + stringResource(R.string.suggestion_rpe, rpe)
    }
}

/** A weight and its unit, or an empty string when the source named none. */
internal fun weightWithUnit(grams: Long?, unit: WeightUnit, label: String): String =
    grams?.let { Weight.format(it, unit) + " " + label }.orEmpty()

/**
 * A load and its unit, stating assistance the way a field does — `-20 kg` (N15, B258).
 *
 * Both halves travel or neither does: a plan or a session states *one* load, so formatting only the weight
 * half answered an assisted movement with a stated `0 kg` — the number the split exists to avoid. Empty
 * when the source named neither half.
 */
internal fun loadWithUnit(
    weightGrams: Long?,
    assistanceGrams: Long?,
    unit: WeightUnit,
    label: String,
): String =
    if (weightGrams == null && assistanceGrams == null) {
        ""
    } else {
        Weight.display(weightGrams ?: 0L, assistanceGrams ?: 0L, unit) + " " + label
    }
