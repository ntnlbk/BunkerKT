package com.ntnlbk.data.ollama


import com.ntnlbk.config.AppConfig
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

    private val baseUrl = AppConfig.ollamaBaseUrl
    private val model = AppConfig.ollamaModel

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
    ): String {
        return executeChat(
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            temperature = temperature,
            formatSchema = null,
        )
    }

    suspend inline fun <reified T> chatStructured(
        systemPrompt: String,
        userPrompt: String,
        schema: JsonObject,
        temperature: Double = 0.6,
    ): T {
        val rawContent = executeChat(
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            temperature = temperature,
            formatSchema = schema,
        )
        return json.decodeFromString<T>(rawContent)
    }

    @PublishedApi
    internal suspend fun executeChat(
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        formatSchema: JsonElement?,
    ): String {
        val requestBody = buildJsonObject {
            put("model", model)
            put("stream", false)
            put("think", AppConfig.ollamaThink)
            if (formatSchema != null) {
                put("format", formatSchema)
            }
            putJsonObject("options") {
                put("temperature", temperature)
                put("num_ctx", AppConfig.ollamaNumCtx)

                put("num_predict", -1)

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


}

@Serializable
private data class OllamaChatResponse(
    val message: OllamaMessage,
)

@Serializable
private data class OllamaMessage(
    val content: String,
)