package com.ntnlbk.data.drawthings

import com.ntnlbk.data.aioutput.Language
import com.ntnlbk.data.aioutput.model.Prompt
import com.ntnlbk.domain.model.Player

class ImagePromptBuilder {

    private val systemPrompt: String by lazy {
        loadPromptFromResource()
    }

    fun build(input: Player): Prompt {
        val userPrompt = buildString {
            appendLine("Create a character portrait prompt based on these details:")
            appendLine("- Gender and age: ${input.sex.value}, ${input.age.value} years old")
            appendLine("- Profession: ${input.profession.value}")
            appendLine("- Health condition: ${input.health.value}")
            appendLine("- Item / Baggage: ${input.baggage.value}")
            appendLine("- Hobby: ${input.hobby.value}")
            appendLine("- Phobia: ${input.phobia.value}")
            appendLine("- Fact 1: ${input.factOne.value}")
            appendLine("- Fact 2: ${input.factTwo.value}")
        }.trim()

        return Prompt(
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
        )
    }

    private fun loadPromptFromResource(): String {
        val path = "prompts/endgame/system-image.md"
        val stream = javaClass.classLoader.getResourceAsStream(path) ?: error("Prompt resource not found: $path")
        return stream.bufferedReader(Charsets.UTF_8).use {
            it.readText().trim()
        }
    }
}