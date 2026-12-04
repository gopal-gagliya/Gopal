package com.ultron.ai.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository
import com.ultron.ai.ui.theme.UltronCyan
import com.ultron.ai.ui.theme.UltronRed

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    geminiService: GeminiService
) {
    val viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(settingsRepository, geminiService)
    )

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SETTINGS",
            style = MaterialTheme.typography.titleLarge,
            color = UltronCyan
        )

        GeminiCard(
            state = state,
            onApiKeyChange = viewModel::updateApiKey,
            onModelChange = viewModel::updateModel,
            onToggleVisibility = viewModel::toggleApiKeyVisibility,
            onTestConnection = viewModel::testConnection,
            onClearKey = viewModel::clearApiKey
        )

        PersonalityCard(
            state = state,
            onPersonalityChange = viewModel::updatePersonality,
            onLanguageChange = viewModel::updateLanguage
        )

        VoiceCard(
            state = state,
            onRateChange = viewModel::updateVoiceRate,
            onPitchChange = viewModel::updateVoicePitch,
            onWakeWordChange = viewModel::updateWakeWord,
            onContinuousChange = viewModel::updateContinuousConversation
        )

        PrivacyCard(
            state = state,
            onMemoryChange = viewModel::updateMemoryEnabled
        )

        Button(
            onClick = viewModel::saveSettings,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save configuration")
        }

        if (state.saveMessage.isNotBlank()) {
            Text(
                text = state.saveMessage,
                color = UltronCyan,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun GeminiCard(
    state: SettingsUiState,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    onTestConnection: () -> Unit,
    onClearKey: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "GEMINI AI",
                style = MaterialTheme.typography.labelLarge,
                color = UltronCyan
            )

            OutlinedTextField(
                value = state.settings.geminiApiKey,
                onValueChange = onApiKeyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Gemini API key") },
                singleLine = true,
                visualTransformation = if (state.apiKeyVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    Text(
                        text = if (state.apiKeyVisible) "HIDE" else "SHOW",
                        color = UltronCyan,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable { onToggleVisibility() }
                    )
                }
            )

            OutlinedTextField(
                value = state.settings.geminiModel,
                onValueChange = onModelChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Gemini model") },
                singleLine = true
            )

            Text(
                text = "Connection: ${state.connectionStatus}",
                color = if (state.connectionStatus.contains("success", ignoreCase = true)) {
                    UltronCyan
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onTestConnection,
                    enabled = !state.isTestingConnection
                ) {
                    if (state.isTestingConnection) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 8.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Text("Test connection")
                }

                OutlinedButton(onClick = onClearKey) {
                    Text("Clear key")
                }
            }
        }
    }
}

@Composable
private fun PersonalityCard(
    state: SettingsUiState,
    onPersonalityChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit
) {
    val languages = listOf("English", "Hindi", "Hinglish", "Telugu")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "AI PERSONALITY",
                style = MaterialTheme.typography.labelLarge,
                color = UltronCyan
            )

            OutlinedTextField(
                value = state.settings.personality,
                onValueChange = onPersonalityChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Personality directive") },
                minLines = 3,
                maxLines = 6
            )

            Text(
                text = "Preferred language",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { language ->
                    FilterChip(
                        selected = state.settings.language == language,
                        onClick = { onLanguageChange(language) },
                        label = { Text(language) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceCard(
    state: SettingsUiState,
    onRateChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onWakeWordChange: (String) -> Unit,
    onContinuousChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "VOICE & WAKE WORD",
                style = MaterialTheme.typography.labelLarge,
                color = UltronCyan
            )

            Text(
                text = "Speech rate: " + String.format("%.1f", state.settings.voiceRate) + "x"
            )

            Slider(
                value = state.settings.voiceRate,
                onValueChange = onRateChange,
                valueRange = 0.5f..2.0f
            )

            Text(
                text = "Voice pitch: " + String.format("%.1f", state.settings.voicePitch) + "x"
            )

            Slider(
                value = state.settings.voicePitch,
                onValueChange = onPitchChange,
                valueRange = 0.5f..2.0f
            )

            OutlinedTextField(
                value = state.settings.wakeWord,
                onValueChange = onWakeWordChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Wake word") },
                singleLine = true
            )

            SettingSwitchRow(
                title = "Continuous conversation",
                description = "Listen for follow-up speech after ULTRON replies.",
                checked = state.settings.continuousConversation,
                onCheckedChange = onContinuousChange
            )
        }
    }
}

@Composable
private fun PrivacyCard(
    state: SettingsUiState,
    onMemoryChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "MEMORY & PRIVACY",
                style = MaterialTheme.typography.labelLarge,
                color = UltronCyan
            )

            SettingSwitchRow(
                title = "Local memory",
                description = "Store approved preferences and important chat context on this device.",
                checked = state.settings.memoryEnabled,
                onCheckedChange = onMemoryChange
            )

            Text(
                text = "ULTRON stores settings locally using DataStore. Gemini API keys are never hardcoded into the source code.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
