package com.ultron.ai.ui.coding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository
import com.ultron.ai.ui.theme.UltronCyan
import com.ultron.ai.ui.theme.UltronRed

@Composable
fun CodingLabScreen(
    settingsRepository: SettingsRepository,
    geminiService: GeminiService
) {
    val viewModel: CodingViewModel = viewModel(
        factory = CodingViewModelFactory(settingsRepository, geminiService)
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
            text = "ULTRON CODING LAB",
            style = MaterialTheme.typography.titleLarge,
            color = UltronCyan
        )

        OutlinedTextField(
            value = state.prompt,
            onValueChange = viewModel::updatePrompt,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Describe code, paste an error, or ask for a Kotlin function")
            },
            minLines = 4,
            maxLines = 10,
            shape = RoundedCornerShape(16.dp)
        )

        Button(
            onClick = viewModel::generate,
            enabled = !state.isLoading && state.prompt.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(end = 10.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Text("Generate with Gemini")
        }

        if (state.error.isNotBlank()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = UltronRed.copy(alpha = 0.12f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = state.error,
                    modifier = Modifier.padding(14.dp),
                    color = UltronRed
                )
            }
        }

        if (state.response.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = state.response,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
