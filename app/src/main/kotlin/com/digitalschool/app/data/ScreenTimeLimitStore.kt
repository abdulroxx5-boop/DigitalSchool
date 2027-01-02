package com.digitalschool.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.screenTimeLimitsDataStore by preferencesDataStore(name = "screen_time_limits")

/**
 * Parent-set daily screen-time limit per child (minutes; absent or 0 = no limit), persisted
 * in DataStore — a setting, not learning evidence, so it stays out of Room and out of
 * backups. Only the limit is stored here; tracked time itself lives in Room
 * (`screen_time_daily`) and the two meet in [ScreenTimeLimitPolicy].
 */
class ScreenTimeLimitStore(private val context: Context) {

    private fun keyFor(childId: String) = longPreferencesKey("limit_$childId")

    /** All limits as childId → minutes (only children with a positive limit appear). */
    val limits: Flow<Map<String, Int>> = context.screenTimeLimitsDataStore.data.map { prefs ->
        prefs.asMap().entries.mapNotNull { (key, value) ->
            val name = key.name
            if (name.startsWith("limit_") && value is Long && value > 0L) {
                name.removePrefix("limit_") to ScreenTimeLimitPolicy.clampMinutes(value.toInt())
            } else {
                null
            }
        }.toMap()
    }

    suspend fun all(): Map<String, Int> = limits.first()

    /** The limit for one child in minutes (0 = no limit). */
    suspend fun minutesFor(childId: String): Int =
        context.screenTimeLimitsDataStore.data.first()[keyFor(childId)]?.let {
            ScreenTimeLimitPolicy.clampMinutes(it.toInt())
        } ?: 0

    /** Sets (or clears, at 0 minutes) one child's daily limit. */
    suspend fun setMinutes(childId: String, minutes: Int) {
        val clamped = ScreenTimeLimitPolicy.clampMinutes(minutes)
        context.screenTimeLimitsDataStore.edit { prefs ->
            if (clamped <= 0) prefs.remove(keyFor(childId)) else prefs[keyFor(childId)] = clamped.toLong()
        }
    }

    /** Drops a deleted child's limit. */
    suspend fun remove(childId: String) {
        context.screenTimeLimitsDataStore.edit { prefs -> prefs.remove(keyFor(childId)) }
    }
}
