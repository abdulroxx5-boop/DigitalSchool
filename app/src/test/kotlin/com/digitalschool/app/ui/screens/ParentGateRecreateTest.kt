package com.digitalschool.app.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.data.ParentSecurityStore
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.RepoFiles
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * S2 regression: ParentGateScreen held its sealed [GateUi] in `rememberSaveable`. GateUi has
 * no Saver and is not Parcelable/Serializable, so the state could not be written to (or
 * restored from) the saved-state Bundle — and `RecoveryShown(code)` would have put the
 * one-time recovery code into persisted saved state. The gate now keeps ui, PIN entry and
 * recovery handling in plain memory and re-derives the screen from stored PIN state.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w1280dp-h800dp-land")
class ParentGateRecreateTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setPin() = runBlocking {
        // A PIN exists, so the gate must land on Unlock — before and after recreation.
        ParentSecurityStore(ApplicationProvider.getApplicationContext()).setupPin("1234")
        Unit
    }

    @Test
    fun gateLandsOnUnlockFromStoredStateWithNoRestoredUiState() {
        // Every test method here is a fresh activity + fresh composition with empty saved
        // state — the exact situation after process death / activity recreation for plain
        // `remember` state. The gate must land on Unlock purely from the stored PIN
        // snapshot, with no UI state restored (and none ever written by the gate itself;
        // that half of the regression is guarded by noSecretStateIsSaveable below).
        compose.setContent {
            DsTheme {
                ParentGateScreen(onBack = {}, onEnter = {})
            }
        }
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("Enter your PIN").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Parent corner").assertIsDisplayed()
        compose.onNodeWithText("Enter your PIN").assertIsDisplayed()
    }

    @Test
    fun noSecretStateIsSaveable() {
        val source = RepoFiles.find(
            "app/src/main/kotlin/com/digitalschool/app/ui/screens/ParentGateScreen.kt",
        ).readText()
        assertFalse(
            "gate UI / PIN / recovery state must never be rememberSaveable",
            Regex("""\bby rememberSaveable\b""").containsMatchIn(source),
        )
        assertFalse(source.contains("rememberSaveable { mutableStateOf<GateUi>"))
    }
}
