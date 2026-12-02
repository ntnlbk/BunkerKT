package com.ntnlbk.data.repository

import com.ntnlbk.data.aioutput.EndGameDTOMapper
import com.ntnlbk.data.aioutput.Language
import com.ntnlbk.data.aioutput.PromptBuilder
import com.ntnlbk.data.aioutput.createEndGameFormatSchema
import com.ntnlbk.data.aioutput.model.EndGameDTO
import com.ntnlbk.data.aioutput.model.Prompt
import com.ntnlbk.data.drawthings.DrawThingsConnector
import com.ntnlbk.data.drawthings.ImagePromptBuilder
import com.ntnlbk.data.ollama.OllamaConnector
import com.ntnlbk.domain.model.endgame.EndGame
import com.ntnlbk.domain.model.endgame.EndGameContext
import com.ntnlbk.domain.repository.EndGameRepository
import io.ktor.server.config.configLoaders
import org.jetbrains.exposed.sql.Database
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
        val endGame = mapper.mapEndGameDTOToEndGameEventDomainModel(result)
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

        if(context.generateArts){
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
                val outFile = File("${it.nickname}.png")
                outFile.writeBytes(pngBytes)
                println("Сохранено: ${outFile.absolutePath} (${pngBytes.size} байт)")
            }
        }

        TODO("Not yet implemented AI INTEGRATION")
    }

}