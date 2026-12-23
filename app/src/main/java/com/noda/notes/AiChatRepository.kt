package com.noda.notes

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

internal data class AiRequestMessage(val role: String, val content: String)

internal object AiChatRepository {
    private const val ENDPOINT = "https://foundation-models.api.cloud.ru/v1/chat/completions"
    private const val MODEL = "GigaChat/GigaChat-4-708B-A41"

    fun reply(messages: List<AiRequestMessage>, notes: List<NotePreview>): String {
        val apiKey = BuildConfig.CLOUD_RU_API_KEY.trim()
        check(apiKey.isNotEmpty()) {
            "Добавь cloudRuApiKey в local.properties в корне проекта, чтобы подключить AI."
        }

        val notesContext = if (notes.isEmpty()) {
            "Заметок пока нет. Скажи об этом, если вопрос требует данных из заметок."
        } else {
            notes.joinToString("\n\n") { note ->
                buildString {
                    append("Заметка: ").append(note.title)
                    val collections = note.collectionNames.joinToString().ifBlank { note.collection }
                    if (collections.isNotBlank()) append("\nКоллекции: ").append(collections)
                    if (note.excerpt.isNotBlank()) append("\nТекст: ").append(note.excerpt.take(1200))
                }
            }
        }
        val requestMessages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", """
                Ты — AI-помощник приложения Noda. Отвечай на русском языке, ясно и кратко.
                Пользовательские заметки — источник личного контекста. Отвечай по ним, когда вопрос касается заметок.
                Не выдумывай факты, которых нет в заметках. Если данных недостаточно, прямо скажи об этом.
                Ты не можешь менять, удалять или создавать заметки. Предлагай действия, но оставляй решение пользователю.

                ЗАМЕТКИ ПОЛЬЗОВАТЕЛЯ:
                $notesContext
            """.trimIndent()))
            messages.forEach { put(JSONObject().put("role", it.role).put("content", it.content)) }
        }
        val payload = JSONObject()
            .put("model", MODEL)
            .put("messages", requestMessages)
            .put("temperature", 0.4)
            .put("max_tokens", 700)
            .toString()

        var lastConnectionError: IOException? = null
        repeat(2) { attempt ->
            try {
                return sendRequest(apiKey, payload)
            } catch (error: IOException) {
                lastConnectionError = error
                if (attempt == 0) Thread.sleep(700)
            }
        }
        throw IOException("Соединение с AI оборвалось после повтора.", lastConnectionError)
    }

    private fun sendRequest(apiKey: String, payload: String): String {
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
            if (status !in 200..299) {
                val detail = runCatching { JSONObject(responseText).optJSONObject("error")?.optString("message") }.getOrNull()
                error(detail?.takeIf { it.isNotBlank() } ?: "Cloud.ru вернул ошибку HTTP $status.")
            }
            val content = JSONObject(responseText)
                .optJSONArray("choices")?.optJSONObject(0)
                ?.optJSONObject("message")?.optString("content")
                ?.trim().orEmpty()
            check(content.isNotBlank()) { "AI вернул пустой ответ. Попробуй ещё раз." }
            return content
        } finally {
            connection.disconnect()
        }
    }
}
