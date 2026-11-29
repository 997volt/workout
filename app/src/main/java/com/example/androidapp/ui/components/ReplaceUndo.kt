package com.example.androidapp.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import com.example.androidapp.R
import com.example.androidapp.domain.model.ReplaceOutcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The replace a screen can still take back after the sheet has closed (ROADMAP N308, N378).
 *
 * The sheet is one route with two entry points — a stalled lift from the program editor, a planned row
 * from the template editor — and its result travels as three entries in the **parent's** saved state:
 * that is what survives the sheet being popped and a rotation underneath it. The keys live here because
 * two screens read them and the nav host writes them, and a screen that spelled one differently would
 * not fail; it would simply offer no undo.
 *
 * One holder rather than a copy per editor (N383): the template editor reached N308's sheet by copying
 * the program editor's collector, and the two copies had already drifted to different types. What each
 * editor still owns is what it does with the take-back — the program editor refreshes its stall card,
 * the template editor does not — so the write stays with the ViewModel and only the offer is shared.
 *
 * [savedStateHandle] is the parent entry's, and [scope] is the ViewModel's, whose lifetime is the
 * entry's: the collector cannot outlive the thing that reads it.
 */
internal class ReplaceUndoState(
    private val savedStateHandle: SavedStateHandle,
    scope: CoroutineScope,
) {
    private val _outcome = MutableStateFlow<ReplaceOutcome?>(null)

    /** The replace on offer, or null when there is none. */
    val outcome: StateFlow<ReplaceOutcome?> = _outcome.asStateFlow()

    init {
        scope.launch {
            savedStateHandle.getStateFlow<String?>(REPLACE_OLD_ID, null).collect { old ->
                if (old == null) return@collect
                // Both ids are needed to offer the undo, so a half-written result is read as none:
                // the nav host writes all three before it pops, and nothing else writes them.
                val newId = savedStateHandle.get<String>(REPLACE_NEW_ID) ?: return@collect
                val setIds = savedStateHandle.get<ArrayList<String>>(REPLACE_SET_IDS).orEmpty()
                savedStateHandle.remove<String>(REPLACE_OLD_ID)
                savedStateHandle.remove<String>(REPLACE_NEW_ID)
                savedStateHandle.remove<ArrayList<String>>(REPLACE_SET_IDS)
                _outcome.value = ReplaceOutcome(old, newId, setIds)
            }
        }
    }

    /** The undo was taken, or the snackbar went away: stop offering it. */
    fun clear() {
        _outcome.value = null
    }
}

/**
 * The replace sheet's result, said once with its way back (ROADMAP N308).
 *
 * Its own composable for both editors (N383) because it is a one-shot: the sentence appears when a
 * replace lands, and the snackbar's own result decides whether *Undo* was taken or the message simply
 * went away. A rotation must not show it again — [ReplaceUndoState] clears the offer in both outcomes.
 */
@Composable
internal fun ReplaceUndoNotice(
    offered: ReplaceOutcome?,
    hostState: SnackbarHostState,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
) {
    val message = stringResource(R.string.program_replace_undo)
    val action = stringResource(R.string.program_replace_undo_action)
    val currentUndo by rememberUpdatedState(onUndo)
    val currentDismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(offered) {
        if (offered == null) return@LaunchedEffect
        val result = hostState.showSnackbar(
            message = message,
            actionLabel = action,
            withDismissAction = true,
        )
        if (result == SnackbarResult.ActionPerformed) currentUndo()
        currentDismiss()
    }
}

/**
 * The parent's saved-state keys for a replace result (ROADMAP N308).
 *
 * The nav host writes all three and [ReplaceUndoState] reads them, so they are named once: a literal
 * spelled differently on one side is an undo that never appears, with nothing to fail.
 */
internal const val REPLACE_OLD_ID = "replaceOldId"

internal const val REPLACE_NEW_ID = "replaceNewId"

internal const val REPLACE_SET_IDS = "replaceSetIds"
