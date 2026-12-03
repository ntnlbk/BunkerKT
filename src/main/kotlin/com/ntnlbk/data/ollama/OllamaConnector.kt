package com.ntnlbk.data.ollama


import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

class OllamaConnector() {

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val httpClient: HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 680_000
            socketTimeoutMillis = 680_000
        }
    }

    suspend fun chat(
        systemPrompt: String,
        userPrompt: String,
        temperature: Double = 0.6,
        think: Boolean = false,
    ): String {
        return executeChat(
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            temperature = temperature,
            think = think,
            formatSchema = null,
        )
    }

    suspend inline fun <reified T> chatStructured(
        systemPrompt: String,
        userPrompt: String,
        schema: JsonObject,
        temperature: Double = 0.6,
        think: Boolean = false,
    ): T {
        val rawContent = executeChat(
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            temperature = temperature,
            think = think,
            formatSchema = schema,
        )
        return json.decodeFromString<T>(rawContent)
    }

    @PublishedApi
    internal suspend fun executeChat(
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        think: Boolean,
        formatSchema: JsonElement?,
    ): String {
        val requestBody = buildJsonObject {
            put("model", MODEL)
            put("stream", false)
            put("think", think)
            if (formatSchema != null) {
                put("format", formatSchema)
            }
            putJsonObject("options") {
                put("temperature", temperature)
                put("num_ctx", 32768)

                put("num_predict", -1)

                put("temperature", 0.7)
                put("top_p", 0.9)
                put("top_k", 40)
                put("min_p", 0.05)

                put("repeat_penalty", 1.12)
                put("repeat_last_n", 256)
            }
            putJsonArray("messages") {
                add(buildJsonObject {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                add(buildJsonObject {
                    put("role", "user")
                    put("content", userPrompt)
                })
            }
        }

        val response = httpClient.post("$baseUrl/api/chat") {
            contentType(ContentType.Application.Json)
            setBody(requestBody)
        }

        if (!response.status.isSuccess()) {
            val errorBody = response.bodyAsText()
            throw Exception("Ollama returned HTTP ${response.status.value}: $errorBody")
        }

        val parsed: OllamaChatResponse = response.body()
        return parsed.message.content.trim()
    }

    companion object {
        private val baseUrl = System.getenv("OLLAMA_BASE_URL")
            ?: "http://localhost:11434"
        private const val MODEL = "gemma4:31b"
    }


}

@Serializable
private data class OllamaChatResponse(
    val message: OllamaMessage,
)

@Serializable
private data class OllamaMessage(
    val content: String,
)