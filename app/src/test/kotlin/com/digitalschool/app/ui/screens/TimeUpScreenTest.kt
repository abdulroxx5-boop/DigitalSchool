package com.digitalschool.app.ui.screens

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.ui.theme.DsTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The time-up state itself: honest break message, and both exits work — switch profile
 * (another child may still have time today) and the parent corner (never gated).
 * Taps use direct semantics actions (see ClassroomMatchTest harness note).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w1280dp-h800dp-land")
class TimeUpScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private fun tap(text: String) {
        val node = compose.onNodeWithText(text).fetchSemanticsNode()
        val clicked = node.config[SemanticsActions.OnClick].action?.invoke() ?: false
        assertTrue("no click action for '$text'", clicked)
        compose.waitForIdle()
    }

    @Test
    fun showsBreakMessageAndBothExitsWork() {
        var switched = false
        var parentOpened = false
        compose.setContent {
            DsTheme {
                TimeUpScreen(onSwitchProfile = { switched = true }, onOpenParent = { parentOpened = true })
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Time for a break").assertExists()
        compose.onNodeWithText("Momo has finished for today. Come back tomorrow for more learning and play!").assertExists()

        tap("Choose another profile")
        assertTrue(switched)

        tap("Parent corner")
        assertTrue(parentOpened)
    }
}
