package com.digitalschool.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.childSessionDataStore by preferencesDataStore(name = "child_session")

/**
 * Persisted "which child is active" selection. The active child survives process death and
 * app restarts: [AppStore] writes the id on every switch and restores it once the children
 * list has loaded from Room (see [restoredChildId]). Only the id is stored — never any
 * learning data.
 */
class ChildSessionStore(private val context: Context) {

    private object Keys {
        val CURRENT_CHILD_ID = stringPreferencesKey("current_child_id")
    }

    val currentChildId: Flow<String?> = context.childSessionDataStore.data.map { prefs ->
        prefs[Keys.CURRENT_CHILD_ID]
    }

    suspend fun current(): String? = currentChildId.first()

    /** Persists the active child id; null clears the selection (child deleted / signed out). */
    suspend fun setCurrentChildId(id: String?) {
        context.childSessionDataStore.edit { prefs ->
            if (id == null) prefs.remove(Keys.CURRENT_CHILD_ID) else prefs[Keys.CURRENT_CHILD_ID] = id
        }
    }
}
