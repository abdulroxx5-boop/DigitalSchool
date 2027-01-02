package com.digitalschool.app.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Minimal owner whose registry the test drives by hand. */
private class ManualLifecycleOwner : LifecycleOwner {
    val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry
}

/**
 * S2 regression: SpeakScreen only stopped recording/playback when it left composition.
 * Backgrounding the activity (ON_PAUSE) while the screen stayed composed left the mic
 * recording and playback running. [StopOnPauseEffect] is the wiring the screen now uses;
 * this drives a real LifecycleRegistry through ON_RESUME/ON_PAUSE transitions.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w1280dp-h800dp-land")
class SpeakLifecycleTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun onPauseFiresTheStopCallbackOncePerPause() {
        val owner = ManualLifecycleOwner()
        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        var pauses by mutableStateOf(0)
        compose.setContent {
            StopOnPauseEffect(owner) { pauses++ }
            Text(text = "pauses=$pauses")
        }
        compose.waitForIdle()
        compose.onNodeWithText("pauses=0").assertIsDisplayed()

        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        compose.waitForIdle()
        compose.onNodeWithText("pauses=1").assertIsDisplayed()

        // Resuming must not fire it, and a second backgrounding fires exactly once more.
        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        compose.waitForIdle()
        compose.onNodeWithText("pauses=1").assertIsDisplayed()

        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        compose.waitForIdle()
        compose.onNodeWithText("pauses=2").assertIsDisplayed()
        assertEquals(2, pauses)
    }
}
