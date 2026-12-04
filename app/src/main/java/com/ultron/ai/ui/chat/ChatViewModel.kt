package com.ultron.ai.ui.chat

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

data class ChatMessage(
    val text: String,
    val isFromUser: Boolean
)

data class ChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            text = "ULTRON online. How may I assist you?",
            isFromUser = false
        )
    ),
    val input: String = "",
    val isLoading: Boolean = false,
    val error: String = ""
)

class ChatViewModel(
    private val settingsRepository: SettingsRepository,
    private val geminiService: GeminiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun updateInput(value: String) {
        _uiState.value = _uiState.value.copy(input = value)
    }

    fun sendMessage() {
        val current = _uiState.value
        val prompt = current.input.trim()

        if (prompt.isEmpty() || current.isLoading) {
            return
        }

        viewModelScope.launch {
            val settings: UltronSettings = settingsRepository.settings.first()

            _uiState.value = current.copy(
                messages = current.messages + ChatMessage(prompt, true),
                input = "",
                isLoading = true,
                error = ""
            )

            val history = current.messages.map { message ->
                if (message.isFromUser) {
                    "user" to message.text
                } else {
                    "model" to message.text
                }
            }

            val result = geminiService.generateText(
                apiKey = settings.geminiApiKey,
                model = settings.geminiModel,
                userMessage = prompt,
                systemPrompt = buildSystemPrompt(settings),
                history = history
            )

            result.fold(
                onSuccess = { reply ->
                    _uiState.value = _uiState.value.copy(
                        messages = _uiState.value.messages +
                            ChatMessage(reply, false),
                        isLoading = false
                    )
                },
                onFailure = { failure ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = failure.message ?: "Unable to contact Gemini."
                    )
                }
            )
        }
    }

    private fun buildSystemPrompt(settings: UltronSettings): String {
        return """
            You are ULTRON AI, an intelligent, professional, confident, loyal, calm and slightly witty male personal AI assistant.

            Respond naturally in the user's preferred language: ${settings.language}.
            Understand Hindi, Hinglish, English and Telugu.
            Be concise unless the user asks for detail.
            For coding, provide complete, correct code and explain important decisions.
            Never claim to perform an Android action unless the user explicitly asks for one and the application supports it.
            Never reveal, repeat, or request API keys in normal conversation.

            Personality directive:
            ${settings.personality}
        """.trimIndent()
    }
}
