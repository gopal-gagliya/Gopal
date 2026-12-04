package com.ultron.ai

import android.app.Application
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository

class UltronApplication : Application() {

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var geminiService: GeminiService
        private set

    override fun onCreate() {
        super.onCreate()

        settingsRepository = SettingsRepository(applicationContext)
        geminiService = GeminiService()
    }
}
