package com.screencontext.api

import com.screencontext.Config
import com.screencontext.ocr.OcrEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ClaudeClient {

    private val apiKey: String = Config.anthropicApiKey.also {
        if (it.isBlank()) throw IllegalStateException(
            "ANTHROPIC_API_KEY is missing. Add it to local.properties."
        )
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json".toMediaType()

    private val systemPrompt = """
        You are a concise productivity assistant. The user has shared text extracted from their screen.
        Analyse what they appear to be working on and provide 2-3 short, specific, actionable suggestions.
        Format as a numbered list. Each suggestion max 1-2 sentences.
        Do not explain what the screen shows — only give useful next steps or insights.
    """.trimIndent()

    suspend fun getSuggestion(rawOcrText: String): String = withContext(Dispatchers.IO) {
        val cleaned = OcrEngine.clean(rawOcrText).take(Config.MAX_OCR_CHARS)

        val body = JSONObject().apply {
            put("model", Config.CLAUDE_MODEL)
            put("max_tokens", 300)
            put("system", systemPrompt)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", "Here is the text from my screen:\n\n$cleaned")
                })
            })
        }

        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(body.toString().toRequestBody(mediaType))
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()
            ?: throw RuntimeException("Empty response from Claude API")

        if (!response.isSuccessful) {
            throw RuntimeException("Claude API error ${response.code}: $responseBody")
        }

        JSONObject(responseBody)
            .getJSONArray("content")
            .getJSONObject(0)
            .getString("text")
            .trim()
    }
}
