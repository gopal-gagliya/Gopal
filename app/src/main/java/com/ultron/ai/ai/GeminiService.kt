package com.ultron.ai.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class GeminiService {

    private val baseUrl = "https://generativelanguage.googleapis.com/v1beta/models/"

    suspend fun generateText(
        apiKey: String,
        model: String = "gemini-flash-latest",
        userMessage: String,
        systemPrompt: String = "",
        history: List<Pair<String, String>> = emptyList(),
        temperature: Float = 0.7f
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val contents = JSONArray()

            if (systemPrompt.isNotBlank()) {
                contents.put(
                    JSONObject()
                        .put("role", "user")
                        .put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", systemPrompt))
                        )
                )
            }

            history.forEach { (role, text) ->
                contents.put(
                    JSONObject()
                        .put("role", role)
                        .put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", text))
                        )
                )
            }

            contents.put(
                JSONObject()
                    .put("role", "user")
                    .put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", userMessage))
                    )
            )

            val payload = JSONObject()
                .put("contents", contents)
                .put(
                    "generationConfig",
                    JSONObject().put("temperature", temperature.toDouble())
                )

            val connection = URL("$baseUrl$model:generateContent?key=$apiKey")
                .openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.outputStream.use { output ->
                output.write(payload.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode
            val stream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseText = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader ->
                    reader.readText()
                }
            }.orEmpty()

            connection.disconnect()

            if (responseCode !in 200..299) {
                return@withContext Result.failure(
                    Exception("Gemini error $responseCode: $responseText")
                )
            }

            val text = JSONObject(responseText)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            Result.success(text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun testConnection(
        apiKey: String,
        model: String = "gemini-flash-latest"
    ): Result<String> =
        generateText(
            apiKey = apiKey,
            model = model,
            userMessage = "Reply with exactly: ULTRON connected"
        )
}
