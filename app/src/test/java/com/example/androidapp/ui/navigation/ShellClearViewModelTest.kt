package com.example.androidapp.ui.navigation

import com.example.androidapp.ui.transfer.ClearOutcome
import com.example.androidapp.ui.transfer.DataClearStore
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The shell's half of Delete everything's answer (B502). */
class ShellClearViewModelTest {

    @Test
    fun aClearThatOutlivesSettings_isSeenAndAcknowledgedByTheShell() {
        // B502: the shell is composed wherever the lifter is, so it is the consumer that must see a success
        // that finishes after Settings has been left (B470).
        val store = DataClearStore()
        val viewModel = ShellClearViewModel(store)

        store.publish(ClearOutcome.Cleared)

        assertThat(viewModel.outcome.value).isEqualTo(ClearOutcome.Cleared)
        viewModel.onOutcomeShown()
        assertThat(store.outcome.value).isNull()
    }
}
