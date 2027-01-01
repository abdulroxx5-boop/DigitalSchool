package com.digitalschool.app.data

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Persisted per-child screen time (accumulated milliseconds).
 *
 * Honest rules:
 *  - Screen time is accumulated only while a child profile is active and the app is in the
 *    foreground. It stops when the parent switches children or the app goes to the background.
 *  - Values are stored per child ID in DataStore (device-local, no network, no accounts).
 *  - Nothing is estimated or invented — the dashboard shows only real accumulated time.
 */
class ScreenTimeStore(private val context: Context) {

    private object Keys {
        fun screenTime(childId: String) = longPreferencesKey("screen_time_$childId")
    }

    private val dataStore by preferencesDataStore(name = "screen_time")

    /** Accumulated screen time in milliseconds for a child (0 if never tracked). */
    suspend fun current(childId: String): Long =
        dataStore.data.first() { it.containsKey(Keys.screenTime(childId)) }
            .getOrNull(Keys.screenTime(childId)) ?: 0

    /** Adds [addedMillis] to a child's accumulated screen time. */
    suspend fun add(childId: String, addedMillis: Long) {
        val now = current(childId)
        dataStore.edit { it[Keys.screenTime(childId)] = now + addedMillis }
    }

    /** Resets a child's screen time (used only when a child profile is deleted). */
    suspend fun reset(childId: String) {
        dataStore.edit { it[Keys.screenTime(childId)] = 0L }
    }
}
