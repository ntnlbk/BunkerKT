package com.ntnlbk.data.aioutput

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

fun createEndGameFormatSchema(): JsonObject {
    val endGameEventSchema = buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("title") { put("type", "string") }
            putJsonObject("eventDescription") { put("type", "string") }
        }
        putJsonArray("required") {
            add(JsonPrimitive("title"))
            add(JsonPrimitive("eventDescription"))
        }
        put("additionalProperties", false)
    }

    val endGamePartSchema = buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("events") {
                put("type", "array")
                put("items", endGameEventSchema)
            }
        }
        putJsonArray("required") {
            add(JsonPrimitive("events"))
        }
        put("additionalProperties", false)
    }

    val nullableEndGamePartSchema = buildJsonObject {
        putJsonArray("anyOf") {
            add(endGamePartSchema)
            add(buildJsonObject { put("type", "null") })
        }
    }

    val survivorEndingSchema = buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("description") { put("type", "string") }
            putJsonObject("playerName") { put("type", "string") }
            putJsonObject("epilogue") { put("type", "string") }
            putJsonObject("artUrl") {
                putJsonArray("anyOf") {
                    add(buildJsonObject { put("type", "string") })
                    add(buildJsonObject { put("type", "null") })
                }
            }
        }
        putJsonArray("required") {
            add(JsonPrimitive("description"))
            add(JsonPrimitive("playerName"))
            add(JsonPrimitive("epilogue"))
            add(JsonPrimitive("artUrl"))
        }
        put("additionalProperties", false)
    }

    return buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("survivors") {
                put("type", "array")
                put("items", survivorEndingSchema)
            }
            put("bunkerPart", endGamePartSchema)
            put("outsidePart", nullableEndGamePartSchema)
        }
        putJsonArray("required") {
            add(JsonPrimitive("survivors"))
            add(JsonPrimitive("bunkerPart"))
            add(JsonPrimitive("outsidePart"))
        }
        put("additionalProperties", false)
    }
}