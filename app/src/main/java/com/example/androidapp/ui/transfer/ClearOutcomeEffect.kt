package com.example.androidapp.ui.transfer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.example.androidapp.domain.DataError

/**
 * One side of the clear's one-shot answer (B456, B502).
 *
 * The answer has two owners because the clear outlives the screen that started it (B470): the shell takes
 * success, because it owns the navigation graph and must drop deleted stacks wherever the lifter is, and
 * Settings takes failure, where the message names the error. A null handler means this composition does not
 * own that result and must leave it for its owner — acknowledging it here would let the other listener miss
 * it.
 *
 * The callbacks are read through `rememberUpdatedState`: this effect is keyed on the outcome, so a
 * lambda captured directly would keep reporting into the composition that asked for the clear.
 */
@Composable
internal fun ClearOutcomeEffect(
    outcome: ClearOutcome?,
    onClear: (() -> Unit)?,
    onFail: ((DataError) -> Unit)?,
    onAcknowledge: () -> Unit,
) {
    val currentOnClear by rememberUpdatedState(onClear)
    val currentOnFail by rememberUpdatedState(onFail)
    val currentOnAcknowledge by rememberUpdatedState(onAcknowledge)
    LaunchedEffect(outcome) {
        when (val result = outcome ?: return@LaunchedEffect) {
            is ClearOutcome.Cleared -> {
                val handle = currentOnClear ?: return@LaunchedEffect
                handle()
            }

            is ClearOutcome.Failed -> {
                val handle = currentOnFail ?: return@LaunchedEffect
                handle(result.error)
            }
        }
        currentOnAcknowledge()
    }
}
