package com.alad.app.data.repository

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class PhraseItem(
    val id: Long,
    val sourceText: String,
    val translatedText: String,
    val targetLang: String
)

object PhrasebookManager {
    private const val FILE_NAME = "phrasebook.json"
    private const val MAX_ITEMS = 200

    fun loadPhrases(context: Context): List<PhraseItem> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                PhraseItem(
                    id = o.optLong("id", 0L),
                    sourceText = o.optString("sourceText", ""),
                    translatedText = o.optString("translatedText", ""),
                    targetLang = o.optString("targetLang", "ar")
                )
            }
        } catch (e: Exception) {
            Log.e("PhrasebookManager", "Failed to load phrasebook", e)
            emptyList()
        }
    }

    fun addPhrase(context: Context, source: String, translated: String, targetLang: String) {
        if (source.isBlank() || translated.isBlank()) return
        val existing = loadPhrases(context).toMutableList()
        existing.add(
            0,
            PhraseItem(
                id = System.currentTimeMillis(),
                sourceText = source.trim(),
                translatedText = translated.trim(),
                targetLang = targetLang
            )
        )
        writeAll(context, existing.take(MAX_ITEMS))
    }

    fun deletePhrase(context: Context, id: Long) {
        val updated = loadPhrases(context).filterNot { it.id == id }
        writeAll(context, updated)
    }

    private fun writeAll(context: Context, items: List<PhraseItem>) {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("sourceText", p.sourceText)
                put("translatedText", p.translatedText)
                put("targetLang", p.targetLang)
            })
        }
        File(context.filesDir, FILE_NAME).writeText(arr.toString())
    }
}
