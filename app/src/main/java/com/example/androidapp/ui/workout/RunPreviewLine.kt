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
import com.example.androidapp.domain.Load
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.RungPreview

/**
 * The run the pending set belongs to, stated whole before its first rung is written (ROADMAP N401).
 *
 * A rung is judged as a group: the load of every rung comes off the anchor, so what the lifter decides when
 * the first one is in front of them is whether to start the run at all. One line rather than a block: the
 * fields below it already state the set being done, and this says what follows it.
 *
 * Three shapes, and the honest one is chosen by what is known rather than by the role: a run whose anchor
 * lifted a bar states every rung's load; a cluster (or partial-reps) run repeats the anchor and says so; and
 * a run whose loads cannot be derived — an assisted or bodyweight anchor, a run naming no value — states the
 * shape, because a number the app would have to withdraw is worse than none.
 *
 * **[follows] says the run starts after the pending set** (ROADMAP N407): while the anchor is pending the line
 * describes what comes next rather than the set on screen, so it is led by *Next:* — otherwise *Drop* could be
 * read as the role of the fields below it.
 */
@Composable
internal fun RunPreviewLine(
    run: RungPreview,
    unit: WeightUnit,
    modifier: Modifier = Modifier,
    follows: Boolean = false,
) {
    val unitLabel = stringResource(
        if (unit == WeightUnit.KILOGRAMS) R.string.suggestion_unit_kg else R.string.suggestion_unit_lb,
    )
    val anchor = run.anchor
    // A rung on a bar is what can be printed. Anything else is the shape: an assisted cluster repeats a
    // machine's help, and "0 kg" is not what the lifter is about to do.
    val loads = run.loads.map { load -> load?.takeIf { it.isBar } }
    val detail = when {
        anchor == null || !anchor.isBar || loads.any { it == null } ->
            stringResource(R.string.run_preview_shape)

        loads.all { it == anchor } -> stringResource(
            R.string.run_preview_repeats,
            weightWithUnit(anchor.weightGrams, unit, unitLabel),
        )

        else -> stringResource(
            R.string.run_preview_loads,
            loads.joinToString(", ") { weightWithUnit(it?.weightGrams, unit, unitLabel) },
            weightWithUnit(anchor.weightGrams, unit, unitLabel),
        )
    }
    val left = pluralStringResource(R.plurals.run_preview_left, run.loads.size, run.loads.size)
    val line = "${run.role.label} · $left · $detail"
    Text(
        text = if (follows) stringResource(R.string.run_preview_next, line) else line,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 4.dp),
    )
}

/** True when this load is something printed: a bar's kilograms and no machine's help beside them. */
private val Load.isBar: Boolean get() = weightGrams > 0L && assistanceGrams <= 0L
