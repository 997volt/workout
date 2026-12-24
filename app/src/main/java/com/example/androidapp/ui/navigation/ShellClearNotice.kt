package com.example.androidapp.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidapp.R
import com.example.androidapp.ui.components.MessageSnackbar
import com.example.androidapp.ui.transfer.ClearOutcome
import com.example.androidapp.ui.transfer.ClearOutcomeEffect

/**
 * The shell's success half of Delete everything (B502): reset the graph, then say what happened.
 *
 * The success is observed here, above the Settings route, because the clear can finish after Settings has
 * been left (B470) and the reset must not wait for that screen to come back. The notice is saveable, as
 * B456/N323 require, and is drawn by the shell's own host outside the generation-keyed NavHost, so the
 * rebuild cannot remove it. Failure stays with Settings, whose message names the error.
 */
@Composable
internal fun rememberShellClearNotice(
    outcome: ClearOutcome?,
    onResetNavigation: () -> Unit,
    onAcknowledge: () -> Unit,
): SnackbarHostState {
    val host = remember { SnackbarHostState() }
    var cleared by rememberSaveable { mutableStateOf(false) }
    val clearedText = stringResource(R.string.clear_done)
    val currentOnReset by rememberUpdatedState(onResetNavigation)
    ClearOutcomeEffect(
        outcome = outcome,
        onClear = {
            currentOnReset()
            cleared = true
        },
        onFail = null,
        onAcknowledge = onAcknowledge,
    )
    MessageSnackbar(
        message = if (cleared) clearedText else null,
        hostState = host,
        onDismiss = { cleared = false },
    )
    return host
}

/**
 * The shell's clear host (B502).
 *
 * The ViewModel is a parameter with a default, as the housekeeping notice's is, so a test can supply its own
 * and the composition rules see the dependency explicitly.
 */
@Composable
internal fun rememberShellClearHost(
    onResetNavigation: () -> Unit,
    clearViewModel: ShellClearViewModel = hiltViewModel(),
): SnackbarHostState {
    val outcome by clearViewModel.outcome.collectAsStateWithLifecycle()
    return rememberShellClearNotice(
        outcome = outcome,
        onResetNavigation = onResetNavigation,
        onAcknowledge = clearViewModel::onOutcomeShown,
    )
}
