package com.digitalschool.app.data

import androidx.compose.runtime.mutableStateMapOf

/**
 * In-memory per-child screen time (accumulated milliseconds).
 *
 * Honest rules:
 *  - Screen time is accumulated only while a child profile is active and the app is in the
 *    foreground. It stops when the parent switches children or the app goes to the background.
 *  - Values are kept in memory only — they reset when the app process is restarted. No data is
 *    written to disk, so nothing is ever overstated or invented.
 *  - Nothing is estimated — the dashboard shows only real tracked time.
 */
class ScreenTimeStore {

    /** Keyed by childId — accumulated screen time in milliseconds. */
    val millis = mutableStateMapOf<String, Long>()

    /** Accumulated screen time in milliseconds for a child (0 if never tracked). */
    fun current(childId: String): Long = millis[childId] ?: 0

    /** Adds [addedMillis] to a child's accumulated screen time. */
    fun add(childId: String, addedMillis: Long) {
        millis[childId] = current(childId) + addedMillis
    }

    /** Resets a child's screen time (used only when a child profile is deleted). */
    fun reset(childId: String) {
        millis.remove(childId)
    }
}
