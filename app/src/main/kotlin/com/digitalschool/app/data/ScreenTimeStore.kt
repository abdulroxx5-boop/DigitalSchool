package com.digitalschool.app.data

import androidx.compose.runtime.mutableStateMapOf

/**
 * In-memory cache of per-child screen time for the current day (accumulated milliseconds).
 * The durable source of truth is Room (`screen_time_daily`, one row per child per day):
 * [AppStore] writes each finalized session delta there and loads the persisted day total
 * when a child becomes active, so totals survive process death and restarts.
 *
 * Honest rules:
 *  - Screen time is accumulated only while a child profile is active and the app is in the
 *    foreground. It stops when the parent switches children or the app goes to the background.
 *  - Nothing is estimated — the dashboard shows only real tracked time, and only for today.
 */
class ScreenTimeStore {

    /** Keyed by childId — accumulated screen time in milliseconds for the current day. */
    val millis = mutableStateMapOf<String, Long>()

    /** Accumulated screen time in milliseconds for a child (0 if never tracked). */
    fun current(childId: String): Long = millis[childId] ?: 0

    /** Adds [addedMillis] to a child's accumulated screen time. */
    fun add(childId: String, addedMillis: Long) {
        millis[childId] = current(childId) + addedMillis
    }

    /** Overwrites a child's cached total (used when loading the persisted day total). */
    fun set(childId: String, millis: Long) {
        this.millis[childId] = millis
    }

    /** Resets a child's screen time (used only when a child profile is deleted). */
    fun reset(childId: String) {
        millis.remove(childId)
    }
}
