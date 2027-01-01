package com.digitalschool.app.engine

import kotlin.random.Random

data class WordRound(val targetIndex: Int, val optionIndices: List<Int>)

/** Deterministic word-recognition rounds: same round index always yields the same round. */
fun generateWordRound(roundIndex: Int, wordCount: Int): WordRound {
    require(wordCount >= 4) { "Need at least 4 words for a round" }
    val rnd = Random(roundIndex * 104729L + 13L)
    val target = rnd.nextInt(wordCount)
    val others = (0 until wordCount).filter { it != target }.shuffled(rnd).take(3)
    val options = (others + target).shuffled(rnd)
    return WordRound(targetIndex = target, optionIndices = options)
}

data class TraceResult(val coverage: Float, val outside: Float) {
    /** A trace passes when the guide is mostly covered and the pen mostly stayed on it. */
    val passes: Boolean get() = coverage >= 0.7f && outside <= 0.4f
}

/**
 * Genuine stroke scoring for tracing: the fraction of guide sample points the finger visited
 * within tolerance, and the fraction of pen points that strayed far from the guide. Pure and
 * normalized (0..1 coordinates), so JVM tests cover it without any Android dependency.
 */
object TraceScorer {
    const val TOLERANCE = 0.09f
    const val OUTSIDE_FACTOR = 2f

    fun score(
        guideStrokes: List<List<Pair<Float, Float>>>,
        userPoints: List<Pair<Float, Float>>,
    ): TraceResult {
        val guideSamples = guideStrokes.flatMap { stroke ->
            stroke.zipWithNext { a, b ->
                listOf(a, Pair((a.first + b.first) / 2f, (a.second + b.second) / 2f))
            }.flatten() + stroke.last()
        }.distinct()
        if (guideSamples.isEmpty() || userPoints.isEmpty()) return TraceResult(coverage = 0f, outside = 1f)

        val outsideLimit = TOLERANCE * OUTSIDE_FACTOR
        val covered = guideSamples.count { sample ->
            userPoints.any { (ux, uy) ->
                val dx = ux - sample.first
                val dy = uy - sample.second
                dx * dx + dy * dy <= TOLERANCE * TOLERANCE
            }
        }
        val strayed = userPoints.count { (ux, uy) ->
            guideSamples.all { (gx, gy) ->
                val dx = ux - gx
                val dy = uy - gy
                dx * dx + dy * dy > outsideLimit * outsideLimit
            }
        }
        return TraceResult(
            coverage = covered.toFloat() / guideSamples.size,
            outside = strayed.toFloat() / userPoints.size,
        )
    }
}
