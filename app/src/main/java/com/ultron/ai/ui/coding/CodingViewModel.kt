package com.ultron.ai.ui.coding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class CodingUiState(
    val prompt: String = "",
    val response: String = "",
    val isLoading: Boolean = false,
    val error: String = ""
)

class CodingViewModel(
    private val settingsRepository: SettingsRepository,
    private val geminiService: GeminiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(CodingUiState())
    val uiState: StateFlow<CodingUiState> = _uiState.asStateFlow()

    fun updatePrompt(value: String) {
        _uiState.value = _uiState.value.copy(prompt = value)
    }

    fun generate() {
        val prompt = _uiState.value.prompt.trim()

        if (prompt.isEmpty() || _uiState.value.isLoading) {
            return
        }

        viewModelScope.launch {
            val settings = settingsRepository.settings.first()

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = "",
                response = ""
            )

            val result = geminiService.generateText(
                apiKey = settings.geminiApiKey,
                model = settings.geminiModel,
                userMessage = prompt,
                systemPrompt = """
                    You are ULTRON AI, an expert Android, Kotlin, Java, Python, C, C++, HTML, CSS and JavaScript coding assistant.

                    Produce complete, production-quality code.
                    State the target language and required dependencies when relevant.
                    Explain the solution briefly after the code.
                    Identify likely bugs and fixes when debugging.
                    Never execute code automatically.
                    Do not include API keys, secrets, or unsafe commands.
                """.trimIndent(),
                temperature = 0.3f
            )

            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        response = response,
                        isLoading = false
                    )
                },
                onFailure = { failure ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = failure.message ?: "Gemini coding request failed."
                    )
                }
            )
        }
    }
}
