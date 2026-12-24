package com.example.androidapp.ui.navigation

import androidx.lifecycle.ViewModel
import com.example.androidapp.ui.transfer.ClearOutcome
import com.example.androidapp.ui.transfer.DataClearStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * The shell's view of Delete everything (B502).
 *
 * The shell owns the navigation graph, so it must see a successful clear whether or not Settings is on screen:
 * the clear outlives that screen (B470), and a tab's saved stack can restore a deleted record while the answer
 * has nowhere to land. Settings keeps the failure, where its message names the error.
 */
@HiltViewModel
class ShellClearViewModel @Inject constructor(
    private val clearStore: DataClearStore,
) : ViewModel() {

    /** The last clear's answer, until the shell has handled its half. */
    val outcome: StateFlow<ClearOutcome?> = clearStore.outcome

    /** The shell handled the outcome, so a later clear starts from empty. */
    fun onOutcomeShown() = clearStore.forget()
}
