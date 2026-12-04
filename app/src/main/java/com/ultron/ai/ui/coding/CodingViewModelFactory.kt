package com.ultron.ai.ui.coding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository

class CodingViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val geminiService: GeminiService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(CodingViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }

        return CodingViewModel(
            settingsRepository = settingsRepository,
            geminiService = geminiService
        ) as T
    }
}
