package com.ultron.ai.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GeminiService(
    private val baseUrl: String = "https://generativelanguage.googleapis.com/"
) {

    private val api: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApi::class.java)
    }

    suspend fun generateText(
        apiKey: String,
        model: String,
        userMessage: String,
        systemPrompt: String,
        history: List<Pair<String, String>> = emptyList(),
        temperature: Float = 0.7f
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "Gemini API key is missing." }
            require(model.isNotBlank()) { "Gemini model is not selected." }

            val contents = buildList {
                history.forEach { (role, text) ->
                    add(
                        GeminiContent(
                            role = role,
                            parts = listOf(GeminiPart(text = text))
                        )
                    )
                }

                add(
                    GeminiContent(
                        role = "user",
                        parts = listOf(GeminiPart(text = userMessage))
                    )
                )
            }

            val request = GenerateContentRequest(
                contents = contents,
                systemInstruction = GeminiContent(
                    role = "system",
                    parts = listOf(GeminiPart(text = systemPrompt))
                ),
                generationConfig = GeminiGenerationConfig(
                    temperature = temperature,
                    maxOutputTokens = 2048
                )
            )

            val response = api.generateContent(
                model = model,
                apiKey = apiKey,
                request = request
            )

            response.error?.let { error ->
                throw IllegalStateException(
                    error.message ?: "Gemini request failed with status ${error.status}."
                )
            }

            val reply = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.mapNotNull { it.text }
                ?.joinToString(separator = "\n")
                ?.trim()

            require(!reply.isNullOrBlank()) {
                "Gemini returned an empty response."
            }

            reply
        }
    }

    suspend fun testConnection(
        apiKey: String,
        model: String
    ): Result<String> {
        return generateText(
            apiKey = apiKey,
            model = model,
            userMessage = "Reply with exactly: ULTRON_ONLINE",
            systemPrompt = "You are ULTRON AI. Follow the user's test instruction precisely.",
            history = emptyList(),
            temperature = 0.0f
        )
    }
}
