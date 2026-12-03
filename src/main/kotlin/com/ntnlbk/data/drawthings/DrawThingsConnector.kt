package com.ntnlbk.data.drawthings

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
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Base64

class DrawThingsConnector {
    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 180_000
            socketTimeoutMillis = 180_000
        }
    }

    private val baseUrl = System.getenv("DRAW_THINGS_BASE_URL")
        ?: "http://localhost:7860"


    suspend fun txt2Img(
        prompt: String,
        negativePrompt: String = "",
        width: Int = 512,
        height: Int = 512,
        steps: Int = 20,
        cfgScale: Double = 5.0,
    ): ByteArray {
        val requestBody = buildJsonObject {
            put("prompt", prompt)
            put("negative_prompt", negativePrompt)
            put("width", width)
            put("height", height)
            put("steps", steps)
            put("cfg_scale", cfgScale)
        }

        val response = httpClient.post("$baseUrl/sdapi/v1/txt2img") {
            contentType(ContentType.Application.Json)
            setBody(requestBody)
        }

        if (!response.status.isSuccess()) {
            val errorBody = response.bodyAsText()
            throw Exception("Draw Things returned HTTP ${response.status.value}: $errorBody")
        }

        val parsed: DrawThingsTxt2ImgResponse = response.body()
        val firstImageBase64 = parsed.images.firstOrNull()
            ?: throw Exception("Draw Things returned an empty images list")

        val cleanBase64 = firstImageBase64.substringAfter(",", firstImageBase64)
        return Base64.getDecoder().decode(cleanBase64)
    }

}

@Serializable
private data class DrawThingsTxt2ImgResponse(
    val images: List<String> = emptyList(),
)