package com.kdai.assistant.ai

import com.kdai.assistant.core.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Sends only the question text to your own FastAPI backend (see /backend). */
class BackendAiProvider(private val settings: Settings) : AiProvider {
    override suspend fun ask(
        text: String,
        lang: String,
        history: List<Pair<Boolean, String>>
    ): String? = withContext(Dispatchers.IO) {
        val base = settings.backendUrl.trim().trimEnd('/')
        if (base.isEmpty()) return@withContext null
        try {
            val conn = URL("$base/ai/chat").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 8000
            conn.readTimeout = 30000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            val token = settings.backendToken.trim()
            if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
            val hist = JSONArray()
            history.takeLast(8).forEach { (fromUser, msg) ->
                hist.put(JSONObject().put("role", if (fromUser) "user" else "assistant").put("content", msg))
            }
            val body = JSONObject().put("message", text).put("language", lang).put("history", hist)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode != 200) return@withContext null
            val resp = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            JSONObject(resp).optString("reply").ifBlank { null }
        } catch (e: Exception) {
            null
        }
    }
}
