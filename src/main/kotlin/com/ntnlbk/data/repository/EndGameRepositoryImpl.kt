package com.ntnlbk.data.repository

import com.ntnlbk.data.aioutput.EndGameDTOMapper
import com.ntnlbk.data.aioutput.Language
import com.ntnlbk.data.aioutput.PromptBuilder
import com.ntnlbk.data.aioutput.createEndGameFormatSchema
import com.ntnlbk.data.aioutput.model.EndGameDTO
import com.ntnlbk.data.drawthings.DrawThingsConnector
import com.ntnlbk.data.drawthings.ImagePromptBuilder
import com.ntnlbk.data.ollama.OllamaConnector
import com.ntnlbk.domain.model.endgame.EndGame
import com.ntnlbk.domain.model.endgame.EndGameContext
import com.ntnlbk.domain.model.endgame.withSurvivorArt
import com.ntnlbk.domain.repository.EndGameRepository
import java.io.File

class EndGameRepositoryImpl(
    private val ollamaConnector: OllamaConnector,
    private val mapper: EndGameDTOMapper,
    private val drawThingsConnector: DrawThingsConnector,
    private val promptBuilder: PromptBuilder,
    private val imagePromptBuilder: ImagePromptBuilder
) : EndGameRepository {


    override suspend fun generateStory(context: EndGameContext): EndGame {


        print("STARTED")
        val jsonOutputSchema = createEndGameFormatSchema()
        val prompt = promptBuilder.createPrompt(Language.RUSSIAN, context)
        println(prompt.systemPrompt)
        println(prompt.userPrompt)
        val result = ollamaConnector.chatStructured<EndGameDTO>(
            systemPrompt = prompt.systemPrompt,
            userPrompt = prompt.userPrompt,
            schema = jsonOutputSchema,
        )
        var endGame = mapper.mapEndGameDTOToEndGameEventDomainModel(result)
        println("Выживших: ${endGame.survivors.size}\n")
        println("Событий в бункере: ${endGame.bunkerPart.events.size}\n")
        println("Событий на поверхности: ${endGame.outsidePart?.events?.size ?: "никто не вышел"}\n")

        endGame.bunkerPart.events.forEach {
            println("${it.title}: ${it.eventDescription}")
        }

        endGame.outsidePart?.events?.forEach {
            println("${it.title}: ${it.eventDescription}")
        }
        endGame.survivors.forEach {
            println("${it.playerName}: ${it.description} ; ${it.epilogue}")
        }

        if (context.generateArts) {
            val portraitsDir = File("storage/portraits").apply { mkdirs() }
            context.players.forEach {
                println("starting generating images for players")
                val ollamaPrompt = imagePromptBuilder.build(it)
                println("prompts for ollama: system: ${ollamaPrompt.systemPrompt} ::: user: ${ollamaPrompt.userPrompt}")
                val imagePrompt = ollamaConnector.chat(
                    systemPrompt = ollamaPrompt.systemPrompt,
                    userPrompt = ollamaPrompt.userPrompt
                )
                println("image prompt: $imagePrompt")
                val pngBytes = drawThingsConnector.txt2Img(
                    prompt = imagePrompt,
                    negativePrompt = "blurry, deformed hands, watermark, text",
                    width = 512,
                    height = 512,
                    steps = 20,
                    cfgScale = 5.0,
                )

                val safeNickname = it.nickname.replace(Regex("[^a-zA-Z0-9а-яА-Я_-]"), "_")
                val fileName = "${safeNickname}_${System.currentTimeMillis()}.png"
                val outFile = File(portraitsDir, fileName)
                outFile.writeBytes(pngBytes)

                val publicUrl = "/portraits/$fileName"
                endGame = endGame.withSurvivorArt(it.nickname, publicUrl)
            }

        }

        return endGame
    }

}