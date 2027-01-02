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
/**
 * Pen strokes for the writing studio, kept strictly separate: every finger lift starts a NEW
 * stroke. The old flat point list drew a stray line from the end of one stroke to the start of
 * the next, inventing ink the child never made. Pure and normalized (0..1), so JVM tests cover
 * the separation without any UI; the scorer still receives every stroke's points flattened —
 * coverage/outside math is order-independent, so scoring is unchanged.
 */
class StrokeAccumulator(private val minDistance: Float = 0.005f) {

    private val internal = mutableListOf<MutableList<Pair<Float, Float>>>()

    /** Snapshot of the strokes drawn so far, in drawing order. */
    val strokes: List<List<Pair<Float, Float>>> get() = internal.map { it.toList() }

    val isEmpty: Boolean get() = internal.all { it.isEmpty() }

    /** Begins a new stroke at [point] — the previous stroke is closed and never connected. */
    fun beginStroke(point: Pair<Float, Float>) {
        internal.add(mutableListOf(point))
    }

    /** Adds [point] to the current stroke when it is far enough from the last point. */
    fun addPoint(point: Pair<Float, Float>): Boolean {
        val current = internal.lastOrNull() ?: return false
        val last = current.lastOrNull() ?: run {
            current.add(point)
            return true
        }
        val dx = point.first - last.first
        val dy = point.second - last.second
        if (kotlin.math.sqrt(dx * dx + dy * dy) <= minDistance) return false
        current.add(point)
        return true
    }

    /** Every drawn point, strokes in order — the scorer's input. */
    fun flatten(): List<Pair<Float, Float>> = internal.flatten()

    fun clear() {
        internal.clear()
    }
}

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
