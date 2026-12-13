package com.alad.app.data.repository

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ArchivedSession(
    val id: Long,
    val timestampFormatted: String,
    val durationSec: Long,
    val turnsCount: Int,
    val avgLatencyMs: Long?,
    val textContent: String,
    val srtContent: String
)

object SessionArchiveManager {
    private const val FILE_NAME = "session_archive.json"
    private const val MAX_SESSIONS = 30

    fun saveSession(
        context: Context,
        durationSec: Long,
        turnsCount: Int,
        avgLatencyMs: Long?,
        textContent: String,
        srtContent: String
    ) {
        if (textContent.isBlank() && srtContent.isBlank()) return
        try {
            val now = System.currentTimeMillis()
            val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val existing = loadSessions(context).toMutableList()
            existing.add(
                0,
                ArchivedSession(
                    id = now,
                    timestampFormatted = fmt.format(Date(now)),
                    durationSec = durationSec,
                    turnsCount = turnsCount,
                    avgLatencyMs = avgLatencyMs,
                    textContent = textContent,
                    srtContent = srtContent
                )
            )
            writeAll(context, existing.take(MAX_SESSIONS))
        } catch (e: Exception) {
            Log.e("SessionArchiveManager", "Failed to save session", e)
        }
    }

    fun loadSessions(context: Context): List<ArchivedSession> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                ArchivedSession(
                    id = obj.optLong("id", 0L),
                    timestampFormatted = obj.optString("timestampFormatted", ""),
                    durationSec = obj.optLong("durationSec", 0L),
                    turnsCount = obj.optInt("turnsCount", 0),
                    avgLatencyMs = if (obj.has("avgLatencyMs") && !obj.isNull("avgLatencyMs")) obj.getLong("avgLatencyMs") else null,
                    textContent = obj.optString("textContent", ""),
                    srtContent = obj.optString("srtContent", "")
                )
            }
        } catch (e: Exception) {
            Log.e("SessionArchiveManager", "Failed to load archive", e)
            emptyList()
        }
    }

    fun deleteSession(context: Context, sessionId: Long) {
        val updated = loadSessions(context).filterNot { it.id == sessionId }
        writeAll(context, updated)
    }

    fun clearArchive(context: Context) {
        val file = File(context.filesDir, FILE_NAME)
        if (file.exists()) file.delete()
    }

    private fun writeAll(context: Context, sessions: List<ArchivedSession>) {
        val arr = JSONArray()
        sessions.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("timestampFormatted", s.timestampFormatted)
                put("durationSec", s.durationSec)
                put("turnsCount", s.turnsCount)
                if (s.avgLatencyMs != null) put("avgLatencyMs", s.avgLatencyMs) else put("avgLatencyMs", JSONObject.NULL)
                put("textContent", s.textContent)
                put("srtContent", s.srtContent)
            })
        }
        File(context.filesDir, FILE_NAME).writeText(arr.toString())
    }
}
