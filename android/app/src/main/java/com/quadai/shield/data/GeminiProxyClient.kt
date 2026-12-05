package com.quadai.shield.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Talks to the Quad AI Shield proxy. The proxy holds the Gemini key; this
 * client only knows the public endpoint, so no secret ever ships in the APK.
 */
class GeminiProxyClient(
    private val endpoint: String,
) {

    suspend fun analyze(text: String): AnalysisResult = withContext(Dispatchers.IO) {
        require(endpoint.isNotBlank()) { "AI proxy endpoint is not configured." }
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }

        try {
            val payload = JSONObject().put("text", text.take(MAX_INPUT)).toString()
            connection.outputStream.use { output ->
                output.write(payload.toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode
            if (status !in 200..299) {
                throw IllegalStateException("AI service returned HTTP $status")
            }

            val body = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            parse(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(body: String): AnalysisResult {
        val json = JSONObject(body)
        val score = json.optInt("score", 0).coerceIn(0, 100)
        val level = json.optString("level")
            .uppercase(Locale.ROOT)
            .let { value -> runCatching { RiskLevel.valueOf(value) }.getOrNull() }
            ?: when {
                score >= 55 -> RiskLevel.HIGH
                score >= 20 -> RiskLevel.CAUTION
                else -> RiskLevel.SAFE
            }

        val signals = json.optJSONArray("signals").toSignals()
        val actions = json.optJSONArray("actions").toStringList()

        return AnalysisResult(
            score = score,
            level = level,
            headline = json.optString("headline").ifBlank { "Gemini risk assessment" },
            summary = json.optString("summary").ifBlank { "Review the signals below before acting." },
            signals = signals,
            actions = actions,
            source = AnalysisSource.GEMINI,
        )
    }

    private fun JSONArray?.toSignals(): List<RiskSignal> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val item = optJSONObject(index) ?: continue
                val title = item.optString("title").trim()
                if (title.isEmpty()) continue
                add(
                    RiskSignal(
                        id = item.optString("id").ifBlank { "gemini_$index" },
                        title = title,
                        detail = item.optString("detail").trim(),
                        weight = item.optInt("weight", 0).coerceIn(0, 100),
                    ),
                )
            }
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val value = optString(index).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 25_000
        const val MAX_INPUT = 4_000
    }
}
