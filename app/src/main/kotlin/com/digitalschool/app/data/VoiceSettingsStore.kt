package com.digitalschool.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.voiceSettingsDataStore by preferencesDataStore(name = "voice_settings")

/** Persisted parent toggle for character-voice narration (device speech engine only). */
class VoiceSettingsStore(private val context: Context) {

    private object Keys {
        val ENABLED = booleanPreferencesKey("voice_enabled")
    }

    val enabled: Flow<Boolean> = context.voiceSettingsDataStore.data.map { prefs ->
        prefs[Keys.ENABLED] ?: true // captions-first app: gentle default voice ON, captions always regardless
    }

    suspend fun current(): Boolean = enabled.first()

    suspend fun setEnabled(value: Boolean) {
        context.voiceSettingsDataStore.edit { it[Keys.ENABLED] = value }
    }
}
