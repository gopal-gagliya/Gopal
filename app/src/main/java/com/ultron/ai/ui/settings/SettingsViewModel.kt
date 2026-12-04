package com.ultron.ai.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository
import com.ultron.ai.data.UltronSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: UltronSettings = UltronSettings(),
    val apiKeyVisible: Boolean = false,
    val isTestingConnection: Boolean = false,
    val connectionStatus: String = "Not tested",
    val saveMessage: String = ""
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val geminiService: GeminiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            _uiState.value = _uiState.value.copy(settings = settings)
        }
    }

    fun toggleApiKeyVisibility() {
        _uiState.value = _uiState.value.copy(
            apiKeyVisible = !_uiState.value.apiKeyVisible
        )
    }

    fun updateApiKey(value: String) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(geminiApiKey = value),
            saveMessage = ""
        )
    }

    fun updateModel(value: String) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(geminiModel = value),
            saveMessage = ""
        )
    }

    fun updatePersonality(value: String) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(personality = value),
            saveMessage = ""
        )
    }

    fun updateLanguage(value: String) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(language = value),
            saveMessage = ""
        )
    }

    fun updateVoiceRate(value: Float) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(voiceRate = value),
            saveMessage = ""
        )
    }

    fun updateVoicePitch(value: Float) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(voicePitch = value),
            saveMessage = ""
        )
    }

    fun updateWakeWord(value: String) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(wakeWord = value),
            saveMessage = ""
        )
    }

    fun updateMemoryEnabled(value: Boolean) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(memoryEnabled = value),
            saveMessage = ""
        )
    }

    fun updateContinuousConversation(value: Boolean) {
        _uiState.value = _uiState.value.copy(
            settings = _uiState.value.settings.copy(continuousConversation = value),
            saveMessage = ""
        )
    }

    fun saveSettings() {
        viewModelScope.launch {
            val settings = _uiState.value.settings

            settingsRepository.saveApiKey(settings.geminiApiKey)
            settingsRepository.saveModel(settings.geminiModel)
            settingsRepository.savePersonality(settings.personality)
            settingsRepository.saveLanguage(settings.language)
            settingsRepository.saveVoiceRate(settings.voiceRate)
            settingsRepository.saveVoicePitch(settings.voicePitch)
            settingsRepository.saveWakeWord(settings.wakeWord)
            settingsRepository.saveMemoryEnabled(settings.memoryEnabled)
            settingsRepository.saveContinuousConversation(settings.continuousConversation)

            _uiState.value = _uiState.value.copy(
                saveMessage = "ULTRON configuration saved."
            )
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            settingsRepository.clearApiKey()

            _uiState.value = _uiState.value.copy(
                settings = _uiState.value.settings.copy(geminiApiKey = ""),
                connectionStatus = "API key cleared",
                saveMessage = "Gemini API key removed."
            )
        }
    }

    fun testConnection() {
        val settings = _uiState.value.settings

        if (settings.geminiApiKey.isBlank()) {
            _uiState.value = _uiState.value.copy(
                connectionStatus = "Enter a Gemini API key first."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isTestingConnection = true,
                connectionStatus = "Testing Gemini connection…"
            )

            val result = geminiService.testConnection(
                apiKey = settings.geminiApiKey,
                model = settings.geminiModel
            )

            result.fold(
                onSuccess = { reply ->
                    _uiState.value = _uiState.value.copy(
                        isTestingConnection = false,
                        connectionStatus = if (
                            reply.contains("ULTRON_ONLINE", ignoreCase = true)
                        ) {
                            "Gemini connected successfully"
                        } else {
                            "Gemini responded: $reply"
                        }
                    )
                },
                onFailure = { failure ->
                    _uiState.value = _uiState.value.copy(
                        isTestingConnection = false,
                        connectionStatus = failure.message
                            ?: "Gemini connection failed."
                    )
                }
            )
        }
    }
}
