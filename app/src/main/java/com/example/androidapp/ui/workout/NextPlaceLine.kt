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
 * are the set above's, because the plan names none for a rung. A held movement inherits the set above's
 * duration instead, since its fields state seconds rather than a rep count (N220).
 *
 * Absent when the plan names no place after this one: there is no next set to describe. Its own file
 * because the exercise block is at the function ceiling this project enforces, and the line is a
 * self-contained reading of one place.
 */
@Composable
internal fun NextPlaceLine(row: SessionExerciseRow, unit: WeightUnit, modifier: Modifier = Modifier) {
    val next = row.nextPlace ?: return
    val numbers = nextPlaceNumbers(
        place = next,
        anchorReps = row.suggestion.reps,
        anchorDurationSeconds = row.suggestion.durationSeconds,
        timed = row.isTimed,
        unit = unit,
    )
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
 * The next place's numbers — the plan's target, with the set above's reps standing in for a rung (N79).
 *
 * A rung's plan row carries no reps: its count is its own place's last performance, else what was just
 * done (N79) — which, while its anchor is pending, is the reps on screen. A held movement has no rep count
 * to inherit, so the set above's duration stands in instead. Null when the plan names neither a count nor
 * a load, so the line states the role alone rather than a number nobody wrote down.
 */
@Composable
private fun nextPlaceNumbers(
    place: PlanSheetRow,
    anchorReps: Int,
    anchorDurationSeconds: Int?,
    timed: Boolean,
    unit: WeightUnit,
): String? {
    val target = place.target
    val unitLabel = stringResource(
        if (unit == WeightUnit.KILOGRAMS) R.string.suggestion_unit_kg else R.string.suggestion_unit_lb,
    )
    val weight = loadWithUnit(target.weightGrams, target.assistanceGrams, unit, unitLabel)
    val duration = targetDurationSeconds(target, anchorDurationSeconds, timed, place.role.isRung)
        ?.let { DurationFormat.ofSeconds(it.toLong()) }
    val reps = target.reps ?: inheritedReps(anchorReps, timed, place.role.isRung)
    return when {
        duration != null && weight.isEmpty() -> duration
        duration != null -> stringResource(R.string.suggestion_hold_at, duration, weight)
        weight.isEmpty() && reps == null -> null
        weight.isEmpty() -> reps?.let { repsText(it) }
        reps == null -> weight
        else -> stringResource(R.string.suggestion_set_shape, reps, weight)
    }
}

/**
 * The seconds the next place inherits from the set above, or the plan's own where it names a hold.
 *
 * Only a rung with no target of its own inherits, and only on a held movement: a counted movement's rung
 * inherits reps instead.
 */
private fun targetDurationSeconds(
    target: PlannedTarget,
    anchorDurationSeconds: Int?,
    timed: Boolean,
    isRung: Boolean,
): Int? = target.durationSeconds ?: anchorDurationSeconds.takeIf { timed && isRung }

/** The reps a rung inherits from the set above; a held movement inherits a duration instead, so null. */
private fun inheritedReps(anchorReps: Int, timed: Boolean, isRung: Boolean): Int? =
    anchorReps.takeIf { !timed && isRung }

/** A count of reps as a phrase: a set with no load still states one, and a bare `5` would read as a number. */
@Composable
private fun repsText(reps: Int): String = pluralStringResource(R.plurals.suggestion_reps, reps, reps)
