package com.digitalschool.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GamesTest {

    @Test
    fun `round generation is deterministic`() {
        assertEquals(generateCountRound(0), generateCountRound(0))
        assertEquals(generateCountRound(7), generateCountRound(7))
    }

    @Test
    fun `every round has four distinct options including the target`() {
        for (i in 0 until 50) {
            val round = generateCountRound(i)
            assertTrue("target out of range: ${round.targetCount}", round.targetCount in 2..6)
            assertEquals(4, round.optionCounts.size)
            assertEquals(
                "options not distinct: ${round.optionCounts}",
                round.optionCounts.size,
                round.optionCounts.distinct().size,
            )
            assertTrue("target missing from options: ${round.optionCounts}", round.targetCount in round.optionCounts)
        }
    }
}
