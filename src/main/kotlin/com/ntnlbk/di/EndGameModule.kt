package com.ntnlbk.di

import com.ntnlbk.data.aioutput.EndGameDTOMapper
import com.ntnlbk.data.aioutput.PromptBuilder
import com.ntnlbk.data.drawthings.DrawThingsConnector
import com.ntnlbk.data.drawthings.ImagePromptBuilder
import com.ntnlbk.data.ollama.OllamaConnector
import com.ntnlbk.data.repository.EndGameRepositoryImpl
import com.ntnlbk.domain.repository.EndGameRepository
import com.ntnlbk.domain.usecase.endgame.GenerateStoryUseCase
import org.koin.dsl.module

val endGameModule = module {

    single { OllamaConnector() }
    single { EndGameDTOMapper() }
    single { DrawThingsConnector() }

    single { PromptBuilder() }
    single{ ImagePromptBuilder() }

    single<EndGameRepository> { EndGameRepositoryImpl(get(), get(), get(), get(), get()) }

    single { GenerateStoryUseCase(get()) }

}