package com.ntnlbk.config

enum class GameLanguage(val code: String) {
    EN("en"),
    RU("ru");

    companion object {
        fun fromEnv(raw: String?): GameLanguage =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: EN
    }
}

data class AppFeaturesConfig(
    val language: GameLanguage,
    val aiEndgameEnabled: Boolean,
    val aiImagesEnabled: Boolean,
    val ollamaBaseUrl: String,
    val drawThingsBaseUrl: String,
    val ollamaModel: String,
    val ollamaNumCtx: Int,
    val ollamaThink: Boolean
)

object AppConfig {
    @Volatile
    private var cached: AppFeaturesConfig? = null

    val current: AppFeaturesConfig
        get() = cached ?: load()

    val language: GameLanguage
        get() = current.language

    val aiEndgameEnabled: Boolean
        get() = current.aiEndgameEnabled

    val aiImagesEnabled: Boolean
        get() = current.aiImagesEnabled

    val ollamaBaseUrl: String
        get() = current.ollamaBaseUrl

    val ollamaModel: String
        get() = current.ollamaModel

    val ollamaNumCtx: Int
        get() = current.ollamaNumCtx

    val ollamaThink: Boolean
        get() = current.ollamaThink

    val drawThingsBaseUrl: String
        get() = current.drawThingsBaseUrl

    fun load(): AppFeaturesConfig {
        val loaded = AppFeaturesConfig(
            language = GameLanguage.fromEnv(System.getenv("GAME_LANGUAGE")),
            aiEndgameEnabled = parseBooleanEnv("AI_ENDGAME_ENABLED", default = false),
            aiImagesEnabled = parseBooleanEnv("AI_IMAGES_ENABLED", default = false),
            ollamaBaseUrl = System.getenv("OLLAMA_BASE_URL")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: "http://host.docker.internal:11434",
            drawThingsBaseUrl = System.getenv("DRAW_THINGS_BASE_URL")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: "http://host.docker.internal:7860",
            ollamaModel = System.getenv("OLLAMA_MODEL")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: "gemma4:31b",
            ollamaNumCtx = System.getenv("OLLAMA_NUM_CTX")
                ?.trim()
                ?.toIntOrNull()
                ?: 32768,
            ollamaThink = parseBooleanEnv("OLLAMA_THINK", default = false),
        )
        cached = loaded
        return loaded
    }

    private fun parseBooleanEnv(name: String, default: Boolean): Boolean {
        val raw = System.getenv(name)?.trim()?.lowercase() ?: return default
        return when (raw) {
            "true", "1", "yes", "y", "on" -> true
            "false", "0", "no", "n", "off" -> false
            else -> default
        }
    }
}