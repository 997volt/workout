package com.example.androidapp.ui.navigation

import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.ui.transfer.ClearOutcome
import com.example.androidapp.ui.transfer.DataClearStore
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The shell's success half of Delete everything (B502). */
@RunWith(AndroidJUnit4::class)
class ShellClearNoticeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun aClearedOutcome_resetsOnce_andIsSaidWithoutSettings() {
        // B502: no Settings route is composed here. The shell still handles the success that finished after
        // that screen was left, resets the graph and raises the notice.
        val store = DataClearStore().apply { publish(ClearOutcome.Cleared) }
        var resets = 0

        composeTestRule.setContent {
            val outcome by store.outcome.collectAsState()
            val host = rememberShellClearNotice(
                outcome = outcome,
                onResetNavigation = { resets++ },
                onAcknowledge = store::forget,
            )
            SnackbarHost(hostState = host)
        }
        composeTestRule.waitForIdle()

        assertThat(resets).isEqualTo(1)
        assertThat(store.outcome.value).isNull()
        composeTestRule.onNodeWithText("Everything deleted").assertExists()
    }

    @Test
    fun theNotice_isKeptOnRecreation_withoutResettingAgain() {
        // B456/N323: the success sentence survives a configuration change; the outcome has already been
        // acknowledged, so the restored notice must not run the reset a second time.
        val store = DataClearStore().apply { publish(ClearOutcome.Cleared) }
        var resets = 0
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent {
            val outcome by store.outcome.collectAsState()
            val host = rememberShellClearNotice(
                outcome = outcome,
                onResetNavigation = { resets++ },
                onAcknowledge = store::forget,
            )
            SnackbarHost(hostState = host)
        }
        composeTestRule.waitForIdle()
        assertThat(resets).isEqualTo(1)

        tester.emulateSavedInstanceStateRestore()
        composeTestRule.waitForIdle()

        assertThat(resets).isEqualTo(1)
        composeTestRule.onNodeWithText("Everything deleted").assertExists()
    }
}
