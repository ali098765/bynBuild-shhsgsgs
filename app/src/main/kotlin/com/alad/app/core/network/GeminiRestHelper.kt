package com.alad.app.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiRestHelper {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun translateText(
        apiKey: String,
        inputText: String,
        targetLang: String,
        targetDialect: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext Result.failure(IllegalStateException("أدخل مفتاح Gemini API أولاً"))
        val dialectHint = if (targetLang == "ar" && targetDialect.isNotBlank()) " ($targetDialect dialect)" else ""
        val prompt = "Translate the following text accurately and naturally into $targetLang$dialectHint. Return ONLY the translation without explanations:\n\n$inputText"
        callGenerateContent(apiKey, prompt)
    }

    suspend fun summarizeTranscript(
        apiKey: String,
        transcript: String,
        targetLang: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext Result.failure(IllegalStateException("أدخل مفتاح Gemini API أولاً"))
        val prompt = "Summarize the following translated session transcript into 4-6 clear, concise bullet points in $targetLang (highlighting main ideas and key takeaways):\n\n${transcript.take(6000)}"
        callGenerateContent(apiKey, prompt)
    }

    private fun callGenerateContent(apiKey: String, prompt: String): Result<String> {
        return try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
            val payload = JSONObject().apply {
                put("contents", JSONArray().put(JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().apply {
                        put("text", prompt)
                    }))
                }))
            }
            val req = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return Result.failure(RuntimeException("HTTP ${resp.code}: ${body.take(180)}"))
                }
                val json = JSONObject(body)
                val text = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text", "")
                    ?.trim()
                    .orEmpty()
                if (text.isEmpty()) Result.failure(RuntimeException("Empty response")) else Result.success(text)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
