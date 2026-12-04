package com.ultron.ai.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ultronDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ultron_settings"
)

data class UltronSettings(
    val geminiApiKey: String = "",
    val geminiModel: String = "gemini-2.5-flash",
    val personality: String = "Professional, confident, calm, loyal, slightly witty male AI butler.",
    val language: String = "English",
    val voiceRate: Float = 1.0f,
    val voicePitch: Float = 1.0f,
    val wakeWord: String = "Hey Ultron",
    val memoryEnabled: Boolean = true,
    val continuousConversation: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val API_KEY = stringPreferencesKey("gemini_api_key")
        val MODEL = stringPreferencesKey("gemini_model")
        val PERSONALITY = stringPreferencesKey("ai_personality")
        val LANGUAGE = stringPreferencesKey("preferred_language")
        val VOICE_RATE = floatPreferencesKey("voice_rate")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val WAKE_WORD = stringPreferencesKey("wake_word")
        val MEMORY_ENABLED = booleanPreferencesKey("memory_enabled")
        val CONTINUOUS_CONVERSATION = booleanPreferencesKey("continuous_conversation")
    }

    val settings: Flow<UltronSettings> = context.ultronDataStore.data.map { preferences ->
        UltronSettings(
            geminiApiKey = preferences[Keys.API_KEY] ?: "",
            geminiModel = preferences[Keys.MODEL] ?: "gemini-2.5-flash",
            personality = preferences[Keys.PERSONALITY]
                ?: "Professional, confident, calm, loyal, slightly witty male AI butler.",
            language = preferences[Keys.LANGUAGE] ?: "English",
            voiceRate = preferences[Keys.VOICE_RATE] ?: 1.0f,
            voicePitch = preferences[Keys.VOICE_PITCH] ?: 1.0f,
            wakeWord = preferences[Keys.WAKE_WORD] ?: "Hey Ultron",
            memoryEnabled = preferences[Keys.MEMORY_ENABLED] ?: true,
            continuousConversation = preferences[Keys.CONTINUOUS_CONVERSATION] ?: false
        )
    }

    suspend fun saveApiKey(value: String) {
        context.ultronDataStore.edit { it[Keys.API_KEY] = value.trim() }
    }

    suspend fun clearApiKey() {
        context.ultronDataStore.edit { it.remove(Keys.API_KEY) }
    }

    suspend fun saveModel(value: String) {
        context.ultronDataStore.edit { it[Keys.MODEL] = value.trim() }
    }

    suspend fun savePersonality(value: String) {
        context.ultronDataStore.edit { it[Keys.PERSONALITY] = value.trim() }
    }

    suspend fun saveLanguage(value: String) {
        context.ultronDataStore.edit { it[Keys.LANGUAGE] = value }
    }

    suspend fun saveVoiceRate(value: Float) {
        context.ultronDataStore.edit { it[Keys.VOICE_RATE] = value }
    }

    suspend fun saveVoicePitch(value: Float) {
        context.ultronDataStore.edit { it[Keys.VOICE_PITCH] = value }
    }

    suspend fun saveWakeWord(value: String) {
        context.ultronDataStore.edit { it[Keys.WAKE_WORD] = value.trim() }
    }

    suspend fun saveMemoryEnabled(value: Boolean) {
        context.ultronDataStore.edit { it[Keys.MEMORY_ENABLED] = value }
    }

    suspend fun saveContinuousConversation(value: Boolean) {
        context.ultronDataStore.edit { it[Keys.CONTINUOUS_CONVERSATION] = value }
    }
}
