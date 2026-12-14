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
import com.example.androidapp.domain.WeightUnit

/**
 * The place after the pending set, stated with its role and numbers (ROADMAP N407).
 *
 * The report: a plan whose fourth set was a drop said *Set 3 of 4* while the lifter was on the anchor, and
 * the drop was invisible until the drop itself was next. The next place's numbers are the plan's own — a
 * rung's load comes off the plan's target for its anchor until the bar is lifted (N79, N407), and its reps
 * are the set above's, because the plan names none for a rung.
 *
 * Absent when the plan names no place after this one: there is no next set to describe. Its own file
 * because the exercise block is at the function ceiling this project enforces, and the line is a
 * self-contained reading of one place.
 */
@Composable
internal fun NextPlaceLine(row: SessionExerciseRow, unit: WeightUnit, modifier: Modifier = Modifier) {
    val next = row.planRows.getOrNull(1) ?: return
    val numbers = nextPlaceNumbers(next, anchorReps = row.suggestion.reps, unit = unit)
    Text(
        text = if (numbers == null) {
            stringResource(R.string.set_next_role, next.role.label)
        } else {
            stringResource(R.string.set_next_role_target, next.role.label, numbers)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 4.dp),
    )
}

/**
 * The numbers the pending set's fields hold, as the place line states them (ROADMAP N407).
 *
 * The suggestion rather than the plan: it is what the fields below actually show, history included where
 * the plan states nothing. Null when neither names a number — the place then stands alone.
 */
@Composable
internal fun numbersFor(suggestion: SetSuggestion, unit: WeightUnit): String? {
    val unitLabel = stringResource(
        if (unit == WeightUnit.KILOGRAMS) R.string.suggestion_unit_kg else R.string.suggestion_unit_lb,
    )
    // A plan finding its weight opens the fields empty (N309): a number the app is not going to log must
    // not be printed as the set.
    val weight = if (suggestion.weightKnown) {
        loadWithUnit(suggestion.weightGrams, suggestion.assistanceGrams, unit, unitLabel)
    } else {
        ""
    }
    val duration = suggestion.durationSeconds?.let { DurationFormat.ofSeconds(it.toLong()) }
    return when {
        duration != null && weight.isEmpty() -> duration
        duration != null -> stringResource(R.string.suggestion_hold_at, duration, weight)
        weight.isEmpty() -> suggestion.reps.takeIf { it > 0 }?.let { repsText(it) }
        else -> stringResource(R.string.suggestion_set_shape, suggestion.reps, weight)
    }
}

/**
 * The next place's numbers — the plan's target, with the set above's reps standing in for a rung (N79).
 *
 * A rung's plan row carries no reps: its count is its own place's last performance, else what was just
 * done (N79) — which, while its anchor is pending, is the reps on screen. Null when the plan names neither
 * a rep count nor a load, so the line states the role alone rather than a number nobody wrote down.
 */
@Composable
private fun nextPlaceNumbers(place: PlanSheetRow, anchorReps: Int, unit: WeightUnit): String? {
    val target = place.target
    val unitLabel = stringResource(
        if (unit == WeightUnit.KILOGRAMS) R.string.suggestion_unit_kg else R.string.suggestion_unit_lb,
    )
    val weight = loadWithUnit(target.weightGrams, target.assistanceGrams, unit, unitLabel)
    val duration = target.durationSeconds?.let { DurationFormat.ofSeconds(it.toLong()) }
    val reps = target.reps ?: anchorReps.takeIf { place.role.isRung }
    return when {
        duration != null && weight.isEmpty() -> duration
        duration != null -> stringResource(R.string.suggestion_hold_at, duration, weight)
        weight.isEmpty() && reps == null -> null
        weight.isEmpty() -> reps?.let { repsText(it) }
        reps == null -> weight
        else -> stringResource(R.string.suggestion_set_shape, reps, weight)
    }
}

/** A count of reps as a phrase: a set with no load still states one, and a bare `5` would read as a number. */
@Composable
private fun repsText(reps: Int): String = pluralStringResource(R.plurals.suggestion_reps, reps, reps)
