package com.digitalschool.app.engine

import kotlin.random.Random

data class CountRound(val targetCount: Int, val optionCounts: List<Int>)

/**
 * Pure deterministic round generator: the same round index always yields the same round,
 * so JVM tests can assert its shape and the game itself stays honest (no dynamic cheating).
 */
fun generateCountRound(roundIndex: Int): CountRound {
    val rnd = Random(roundIndex * 7919L + 41L)
    val target = rnd.nextInt(2, 7) // 2..6 dots
    val others = (1..7).filter { it != target }.shuffled(rnd).take(3)
    val options = (others + target).shuffled(rnd)
    return CountRound(targetCount = target, optionCounts = options)
}
