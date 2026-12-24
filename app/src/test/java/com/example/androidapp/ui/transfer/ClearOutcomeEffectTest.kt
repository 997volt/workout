package com.example.androidapp.ui.transfer

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.DataError
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The clear's one-shot answer, split between the shell and Settings (B456, B502). */
@RunWith(AndroidJUnit4::class)
class ClearOutcomeEffectTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun aClearedOutcome_isSaidOnce_andAcknowledged() {
        val store = DataClearStore().apply { publish(ClearOutcome.Cleared) }
        var said = 0

        composeTestRule.setContent {
            val outcome by store.outcome.collectAsState()
            ClearOutcomeEffect(
                outcome = outcome,
                onClear = { said++ },
                onFail = null,
                onAcknowledge = store::forget,
            )
        }
        composeTestRule.waitForIdle()

        assertThat(said).isEqualTo(1)
        assertThat(store.outcome.value).isNull()
    }

    @Test
    fun aClearedOutcome_leftForTheShell_isNotAcknowledgedBySettings() {
        // B502: success belongs to the shell, which must see it even when Settings is gone. A consumer that
        // does not own it must not consume it, or the shell could miss the one emission.
        val store = DataClearStore().apply { publish(ClearOutcome.Cleared) }
        var failures = 0

        composeTestRule.setContent {
            val outcome by store.outcome.collectAsState()
            ClearOutcomeEffect(
                outcome = outcome,
                onClear = null,
                onFail = { failures++ },
                onAcknowledge = store::forget,
            )
        }
        composeTestRule.waitForIdle()

        assertThat(failures).isEqualTo(0)
        assertThat(store.outcome.value).isEqualTo(ClearOutcome.Cleared)
    }

    @Test
    fun aFailedOutcome_leftForSettings_isNotAcknowledgedByTheShell() {
        val store = DataClearStore().apply {
            publish(ClearOutcome.Failed(DataError.Storage(IllegalStateException("db"))))
        }
        var clears = 0

        composeTestRule.setContent {
            val outcome by store.outcome.collectAsState()
            ClearOutcomeEffect(
                outcome = outcome,
                onClear = { clears++ },
                onFail = null,
                onAcknowledge = store::forget,
            )
        }
        composeTestRule.waitForIdle()

        assertThat(clears).isEqualTo(0)
        assertThat(store.outcome.value).isInstanceOf(ClearOutcome.Failed::class.java)
    }

    @Test
    fun theFailureMessage_survivesARecreatedComposition() {
        // Settings keeps the failure message in rememberSaveable (B456/N323); this host mirrors that
        // contract, including the effect acknowledging the store before the screen is recreated.
        val store = DataClearStore().apply {
            publish(ClearOutcome.Failed(DataError.Storage(IllegalStateException("db"))))
        }
        val tester = StateRestorationTester(composeTestRule)
        tester.setContent { MessageHost(store) }

        composeTestRule.onNodeWithTag(TAG).assertTextEquals("Failed")

        tester.emulateSavedInstanceStateRestore()

        composeTestRule.onNodeWithTag(TAG).assertTextEquals("Failed")
    }

    @Composable
    private fun MessageHost(store: DataClearStore) {
        var message by rememberSaveable { mutableStateOf<String?>(null) }
        val outcome by store.outcome.collectAsState()
        ClearOutcomeEffect(
            outcome = outcome,
            onClear = null,
            onFail = { message = "Failed" },
            onAcknowledge = store::forget,
        )
        Text(message ?: "none", modifier = Modifier.testTag(TAG))
    }

    private companion object {
        const val TAG = "clear-message"
    }
}
