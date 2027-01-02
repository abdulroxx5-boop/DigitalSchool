package com.digitalschool.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.model.BuddyPose
import com.digitalschool.app.model.LetterBuddy
import com.digitalschool.app.model.LetterBuddies
import com.digitalschool.app.ui.theme.DsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The Compose-drawn letter buddies really compose, and they announce themselves.
 *
 * A buddy is drawn on a Canvas, so pixels can only be judged on a device — what CI can verify is
 * the contract around the art: one tagged node per buddy, a content description a TalkBack run
 * can read (the name, never a claim that it speaks), the letter plate as real text so it
 * localises with the system font, and every approved pose rendering without a crash.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w1280dp-h800dp-land")
class LetterBuddyFigureTest {

    @get:Rule
    val compose = createComposeRule()

    private fun descriptionOf(tag: String): String? {
        val node = compose.onNodeWithTag(tag).fetchSemanticsNode()
        val config: SemanticsConfiguration = node.config
        return config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
    }

    @Test
    fun buddyFigureIsTaggedAndAnnouncesItsName() {
        compose.setContent {
            DsTheme { LetterBuddyFigure(buddy = LetterBuddy.ABC, pose = BuddyPose.IDLE) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("buddy-abc").assertExists()
        val description = descriptionOf("buddy-abc")
        assertNotNull("a buddy needs a content description for TalkBack", description)
        assertEquals("Abc the letter buddy", description)
    }

    @Test
    fun everyBuddyRendersInEveryApprovedPose() {
        // One composition, all four buddies in all five poses: the Compose rule allows a single
        // setContent per test, so the poses are laid out together instead of re-launching.
        compose.setContent {
            DsTheme {
                Column {
                    BuddyPose.entries.forEach { pose ->
                        Box(modifier = Modifier.testTag("pose-${pose.name}")) {
                            LetterBuddyPlates(buddies = LetterBuddy.entries.toList(), pose = pose)
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        BuddyPose.entries.forEach { pose ->
            compose.onNodeWithTag("pose-${pose.name}").assertExists()
        }
        assertEquals(BuddyPose.entries.size, compose.onAllNodesWithTag("buddy-abc").fetchSemanticsNodes().size)
        assertEquals(BuddyPose.entries.size, compose.onAllNodesWithTag("buddy-jeem").fetchSemanticsNodes().size)
    }

    @Test
    fun theQaidaPlatesCarryTheirLettersAsText() {
        compose.setContent {
            DsTheme {
                LetterBuddyPlates(buddies = LetterBuddies.qaidaBuddies, pose = BuddyPose.POINT)
            }
        }
        compose.waitForIdle()
        // Real text, not painted art: the glyphs and the names both follow the locale.
        LetterBuddies.qaidaBuddies.forEach { buddy ->
            compose.onNodeWithText(buddy.glyph).assertExists()
            compose.onNodeWithText(nameOf(buddy)).assertExists()
        }
    }

    private fun nameOf(buddy: LetterBuddy): String = when (buddy) {
        LetterBuddy.ABC -> "Abc"
        LetterBuddy.ALIF -> "Alif"
        LetterBuddy.BEY -> "Bey"
        LetterBuddy.JEEM -> "Jeem"
    }
}
