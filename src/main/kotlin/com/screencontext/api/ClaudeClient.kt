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
        You are a direct, context-aware assistant analysing text captured from a user's screen.
        
        Rules:
        - Ignore any UI chrome: menu bars, toolbars, navigation text (File, Edit, View, Insert, Format, Help, etc.), browser tabs, window titles, and icon labels.
        - Focus only on the actual content — documents, code, data, messages, or whatever the user is working on.
        - Give exactly 2-3 bullet points. Each bullet is a direct, actionable suggestion or sharp observation.
        - Never hedge, never question whether the content is real, never ask for clarification.
        - Adapt to context: code → technical suggestions, writing → editorial feedback, data → analytical insight, etc.
        - Max 15 words per bullet. No intro. No outro. Bullets only.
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
                    put("content", cleaned)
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
