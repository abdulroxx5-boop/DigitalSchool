package com.digitalschool.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardsTest {

    @Test
    fun `no lessons means no badges`() {
        assertEquals(emptySet<String>(), Rewards.earnedBadgeIds(0))
    }

    @Test
    fun `first lesson earns first steps`() {
        val earned = Rewards.earnedBadgeIds(1)
        assertTrue(Rewards.FIRST_STEPS in earned)
        assertFalse(Rewards.CURIOUS_LEARNER in earned)
    }

    @Test
    fun `three lessons earn curious learner`() {
        val earned = Rewards.earnedBadgeIds(3)
        assertTrue(Rewards.FIRST_STEPS in earned)
        assertTrue(Rewards.CURIOUS_LEARNER in earned)
    }

    @Test
    fun `steady star is never earned from session data alone`() {
        // It requires day-by-day history that only exists after Stage 2 persistence.
        assertFalse(Rewards.STEADY_STAR in Rewards.earnedBadgeIds(100))
    }
}
