package com.ntnlbk.data.aioutput

import com.ntnlbk.data.aioutput.model.Prompt
import com.ntnlbk.domain.model.endgame.EndGameContext

class PromptBuilder {
    fun createPrompt(language: Language, context: EndGameContext): Prompt {

        val systemPrompt = loadPromptFromResource(language)
        val userPrompt = createUserPrompt(language, context)

        return Prompt(
            systemPrompt = systemPrompt, userPrompt = userPrompt
        )
    }

    private fun createUserPrompt(language: Language, context: EndGameContext): String {
        val userPrompt = buildString {
            appendCatastropheSection(language, context)
            appendSurvivorsSection(language, context)
        }
        return userPrompt
    }

    private fun StringBuilder.appendCatastropheSection(language: Language, context: EndGameContext) {
        when (language) {
            Language.RUSSIAN -> {
                appendLine(
                    "## Описание катастрофы и внешнего мира, количества выживших людей во всём мире, " +
                            "бункера (его размеры, особенности, снаряжение, доступное в бункере, количество пропитания, " +
                            "время пребывания в бункере)"
                )
                appendLine("- Катастрофа: ${context.catastropheDescription}")
                appendLine("- Бункер: ${context.bunkerDescription}")
                appendLine("- Снаряжение бункера: ${context.bunkerInventory}")
            }

            Language.ENGLISH -> {

            }
        }
    }

    private fun StringBuilder.appendSurvivorsSection(language: Language, context: EndGameContext) {
        when (language) {
            Language.RUSSIAN -> {
                appendLine(
                    "## Описание выживших игроков - это игроки, которые прошли в бункер и начинают выживать там." +
                            "У каждого игрока описан возраст, профессия, хобби, фобия, интересные факты, багаж," +
                            "состояние здоровья, фертильность и так далее. Каждая характеристика каждого игрока так или иначе " +
                            "влияет на исход бункера"
                )
                appendLine("- Прошло в бункер игроков: ${context.players.size}. Описание каждого игрока: ")
                context.players.forEachIndexed { index, player ->
                    appendLine("### ${index + 1}. ${player.nickname}")
                    appendLine("- Пол и возраст: ${player.sex.value} ${player.age.value}")
                    appendLine("- Профессия и стаж: ${player.profession.value}, стаж ${player.workExperience.value} лет")
                    appendLine("- Состояние здоровья: ${player.health.value}, степень тяжести: ${player.healthScore.value}%")
                    appendLine("- Фертильность: ${player.biology.value}")
                    appendLine("- Хобби: ${player.hobby.value}")
                    appendLine("- Фобия: ${player.phobia.value}")
                    appendLine("- Багаж: ${player.baggage.value}")
                    appendLine("- Факт 1: ${player.factOne.value}")
                    appendLine("- Факт 2: ${player.factTwo.value}")
                }
            }

            Language.ENGLISH -> {

            }
        }
    }

    private fun loadPromptFromResource(language: Language): String {
        val path = when (language) {
            Language.RUSSIAN -> "prompts/endgame/system-ru.md"
            Language.ENGLISH -> "prompts/endgame/system-en.md"
        }
        val stream = javaClass.classLoader.getResourceAsStream(path) ?: error("Prompt resource not found: $path")
        return stream.bufferedReader(Charsets.UTF_8).use {
            it.readText().trim()
        }
    }
}

enum class Language {
    RUSSIAN, ENGLISH
}