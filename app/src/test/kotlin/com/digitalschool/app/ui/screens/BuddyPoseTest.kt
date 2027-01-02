package com.digitalschool.app.ui.screens

import com.digitalschool.app.model.BuddyPose
import com.digitalschool.app.engine.FlowPhase
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lesson flow → letter-buddy pose (05_CHARACTER_SYSTEM.md §7).
 *
 * The mapping is the whole "character reacts to learning" story for the two worlds that have a
 * buddy, so it is pinned here: greeting waves, teaching points, a question or a visible hint
 * thinks, a correct answer and the summary cheer — and a wrong answer never gets a sad or
 * mocking face, because the spec forbids a wince and encouragement is the guides' job.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BuddyPoseTest {

    @Test
    fun `welcome waves and teaching points`() {
        assertEquals(BuddyPose.WAVE, buddyPoseFor(FlowPhase.WELCOME, hintVisible = false))
        assertEquals(BuddyPose.POINT, buddyPoseFor(FlowPhase.TEACHING, hintVisible = false))
        assertEquals(BuddyPose.POINT, buddyPoseFor(FlowPhase.LISTEN, hintVisible = false))
    }

    @Test
    fun `question moments think`() {
        assertEquals(BuddyPose.THINK, buddyPoseFor(FlowPhase.MATCH, hintVisible = false))
        assertEquals(BuddyPose.THINK, buddyPoseFor(FlowPhase.AWAITING_ANSWER, hintVisible = false))
        assertEquals(BuddyPose.THINK, buddyPoseFor(FlowPhase.TEACHING, hintVisible = true))
        assertEquals(BuddyPose.THINK, buddyPoseFor(FlowPhase.LISTEN, hintVisible = true))
    }

    @Test
    fun `success celebrates and the summary celebrates`() {
        assertEquals(BuddyPose.CHEER, buddyPoseFor(FlowPhase.FEEDBACK_CORRECT, hintVisible = false))
        assertEquals(BuddyPose.CHEER, buddyPoseFor(FlowPhase.SUMMARY, hintVisible = false))
    }

    @Test
    fun `a wrong answer stays calm — never a negative pose`() {
        // The buddy is decorative encouragement: idle, not a frown, not an alarm.
        assertEquals(BuddyPose.IDLE, buddyPoseFor(FlowPhase.FEEDBACK_WRONG, hintVisible = false))
        // Hint state must not turn a wrong answer into a think pose: calm wins here.
        assertEquals(BuddyPose.IDLE, buddyPoseFor(FlowPhase.FEEDBACK_WRONG, hintVisible = true))
    }

    @Test
    fun `every phase maps to one of the five approved poses`() {
        val allowed = BuddyPose.entries.toSet()
        FlowPhase.entries.forEach { phase ->
            listOf(false, true).forEach { hint ->
                val pose = buddyPoseFor(phase, hint)
                assertEquals("$phase/$hint produced a pose outside the approved library", true, pose in allowed)
            }
        }
    }
}
