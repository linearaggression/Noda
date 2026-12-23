package com.noda.notes

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Uses the configured chat model to select notes that match a natural language query. */
internal object NoteSearchRepository {
    private const val ENDPOINT = "https://foundation-models.api.cloud.ru/v1/chat/completions"
    private const val MODEL = "GigaChat/GigaChat-4-708B-A41"

    fun findRelevant(query: String, notes: List<NotePreview>): List<Int> {
        if (notes.isEmpty()) return emptyList()
        val apiKey = BuildConfig.CLOUD_RU_API_KEY.trim()
        check(apiKey.isNotEmpty()) { "Cloud.ru API key is not configured." }

        val noteList = JSONArray().apply {
            notes.forEachIndexed { index, note ->
                put(JSONObject()
                    .put("id", index)
                    .put("title", note.title)
                    .put("text", note.excerpt))
            }
        }
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", """
                Select notes relevant to the user's search query by comparing its meaning with each note title and full text.
                Return only a JSON array of integer ids, ordered from most relevant to less relevant, with at most 8 ids.
                Exclude notes that are only weakly or accidentally related. If nothing is relevant, return [].
                Do not add explanations, Markdown, or ids not present in the input.
            """.trimIndent()))
            .put(JSONObject().put("role", "user").put("content", "Search query: $query\n\nNotes:\n$noteList"))
        val payload = JSONObject()
            .put("model", MODEL)
            .put("messages", messages)
            .put("temperature", 0.1)
            .put("max_tokens", 160)
            .toString()

        val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 60_000
            doOutput = true
            useCaches = false
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Connection", "close")
        }
        try {
            connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val responseText = (if (status in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            check(status in 200..299) { "Cloud.ru returned HTTP $status." }
            val answer = JSONObject(responseText)
                .optJSONArray("choices")?.optJSONObject(0)
                ?.optJSONObject("message")?.optString("content")
                ?.trim().orEmpty()
            val json = answer.removePrefix("```").removeSuffix("```").trim()
                .removePrefix("json").trim()
            val ids = JSONArray(json)
            return (0 until ids.length()).mapNotNull { position ->
                ids.optInt(position, -1).takeIf { it in notes.indices }
            }.distinct()
        } finally {
            connection.disconnect()
        }
    }
}
