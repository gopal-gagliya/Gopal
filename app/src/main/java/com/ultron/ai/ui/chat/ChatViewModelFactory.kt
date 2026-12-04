package com.ultron.ai.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository

class ChatViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val geminiService: GeminiService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }

        return ChatViewModel(
            settingsRepository = settingsRepository,
            geminiService = geminiService
        ) as T
    }
}
