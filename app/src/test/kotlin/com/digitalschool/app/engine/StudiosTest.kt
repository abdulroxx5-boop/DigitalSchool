package com.digitalschool.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudiosTest {

    // ---- Word rounds ----

    @Test
    fun `word rounds are deterministic`() {
        assertEquals(generateWordRound(3, 8), generateWordRound(3, 8))
    }

    @Test
    fun `word rounds have four distinct options including the target`() {
        for (i in 0 until 40) {
            val round = generateWordRound(i, 8)
            assertEquals(4, round.optionIndices.size)
            assertEquals(round.optionIndices.size, round.optionIndices.distinct().size)
            assertTrue(round.targetIndex in round.optionIndices)
            assertTrue(round.targetIndex in 0 until 8)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `word rounds need at least four words`() {
        generateWordRound(0, 3)
    }

    // ---- Trace scorer ----

    private fun guide(vararg pts: Pair<Float, Float>) = listOf(pts.toList())

    private fun traceAlong(vararg pts: Pair<Float, Float>, step: Float = 0.02f): List<Pair<Float, Float>> {
        val points = mutableListOf<Pair<Float, Float>>()
        for (i in 0 until pts.size - 1) {
            val a = pts[i]
            val b = pts[i + 1]
            val dx = b.first - a.first
            val dy = b.second - a.second
            val dist = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
            val steps = (dist / step).toInt().coerceAtLeast(1)
            for (s in 0 until steps) {
                val t = s.toFloat() / steps
                points.add(Pair(a.first + dx * t, a.second + dy * t))
            }
        }
        if (pts.isNotEmpty()) points.add(pts.last())
        return points
    }

    @Test
    fun `perfect trace covers the whole guide`() {
        val g = guide(Pair(0.1f, 0.5f), Pair(0.9f, 0.5f))
        val result = TraceScorer.score(listOf(g), traceAlong(Pair(0.1f, 0.5f), Pair(0.9f, 0.5f)))
        assertTrue("coverage=${result.coverage}", result.coverage >= 0.99f)
        assertTrue(result.passes)
    }

    @Test
    fun `empty trace scores zero and fails`() {
        val g = guide(Pair(0.1f, 0.5f), Pair(0.9f, 0.5f))
        val result = TraceScorer.score(listOf(g), emptyList())
        assertEquals(0f, result.coverage)
        assertFalse(result.passes)
    }

    @Test
    fun `partial trace fails the threshold`() {
        val g = guide(Pair(0.1f, 0.5f), Pair(0.9f, 0.5f))
        val result = TraceScorer.score(listOf(g), traceAlong(Pair(0.1f, 0.5f), Pair(0.3f, 0.5f)))
        assertTrue("coverage=${result.coverage}", result.coverage < 0.7f)
        assertFalse(result.passes)
    }

    @Test
    fun `pen far from the guide counts as outside`() {
        val g = guide(Pair(0.1f, 0.5f), Pair(0.9f, 0.5f))
        val farAway = traceAlong(Pair(0.1f, 0.95f), Pair(0.9f, 0.95f))
        val result = TraceScorer.score(listOf(g), farAway)
        assertTrue("outside=${result.outside}", result.outside > 0.4f)
        assertTrue("coverage=${result.coverage}", result.coverage < 0.1f)
        assertFalse(result.passes)
    }

    @Test
    fun `closed shape guide can be covered by a circular trace`() {
        val circle: List<List<Pair<Float, Float>>> = listOf(
            (0 until 12).map { i ->
                val angle = Math.PI * 2 * i / 12
                Pair(0.5f + (0.3f * Math.cos(angle)).toFloat(), 0.5f + (0.38f * Math.sin(angle)).toFloat())
            },
        )
        val userPoints = (0 until 120).map { i ->
            val angle = Math.PI * 2 * i / 120
            Pair(0.5f + (0.3f * Math.cos(angle)).toFloat(), 0.5f + (0.38f * Math.sin(angle)).toFloat())
        }
        val result = TraceScorer.score(circle, userPoints)
        assertTrue("coverage=${result.coverage}", result.passes)
    }
}
