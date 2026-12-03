package com.ntnlbk.presentation.dto.mapper

import com.ntnlbk.domain.model.endgame.EndGame
import com.ntnlbk.domain.model.endgame.EndGameEvent
import com.ntnlbk.domain.model.endgame.EndGamePart
import com.ntnlbk.domain.model.endgame.SurvivorEnding
import com.ntnlbk.presentation.dto.model.endgame.EndGameEventWsDTO
import com.ntnlbk.presentation.dto.model.endgame.EndGamePartWsDTO
import com.ntnlbk.presentation.dto.model.endgame.EndGameWsDTO
import com.ntnlbk.presentation.dto.model.endgame.SurvivorEndingWsDTO

class EndGameWsDTOMapper {

    private fun survivorEndingDomainToWsDTO(domain: SurvivorEnding): SurvivorEndingWsDTO {
        return SurvivorEndingWsDTO(
            description = domain.description,
            playerName = domain.playerName,
            epilogue = domain.epilogue,
            artUrl = domain.artUrl,
        )
    }

    private fun mapEndGamePartDominToWsDTO(domain: EndGamePart): EndGamePartWsDTO {
        return EndGamePartWsDTO(
            events = domain.events.map { mapEndGameEventDomainToWsDTO(it) }
        )
    }

    private fun mapEndGameEventDomainToWsDTO(domain: EndGameEvent): EndGameEventWsDTO {
        return EndGameEventWsDTO(
            title = domain.title,
            eventDescription = domain.eventDescription,
        )
    }

    fun mapEndGameDomainToEndGameWsDTO(domain: EndGame): EndGameWsDTO {
        return EndGameWsDTO(
            survivors = domain.survivors.map { survivorEndingDomainToWsDTO(it) },
            bunkerPart = mapEndGamePartDominToWsDTO(domain.bunkerPart),
            outsidePart = if (domain.outsidePart != null) mapEndGamePartDominToWsDTO(domain.outsidePart) else null,
        )
    }

    private fun survivorEndingWsDTOToDomain(wsDTO: SurvivorEndingWsDTO): SurvivorEnding {
        return SurvivorEnding(
            description = wsDTO.description,
            playerName = wsDTO.playerName,
            epilogue = wsDTO.epilogue,
            artUrl = wsDTO.artUrl,
        )
    }

    private fun mapEndGamePartWsDTOToDomain(wsDTO: EndGamePartWsDTO): EndGamePart {
        return EndGamePart(
            events = wsDTO.events.map { mapEndGameEventWsDTOToDomain(it) }
        )
    }

    private fun mapEndGameEventWsDTOToDomain(wsDTO: EndGameEventWsDTO): EndGameEvent {
        return EndGameEvent(
            title = wsDTO.title,
            eventDescription = wsDTO.eventDescription,
        )
    }

    fun mapEndGameWsDTOToDomain(wsDTO: EndGameWsDTO): EndGame {
        return EndGame(
            survivors = wsDTO.survivors.map { survivorEndingWsDTOToDomain(it) },
            bunkerPart = mapEndGamePartWsDTOToDomain(wsDTO.bunkerPart),
            outsidePart = if (wsDTO.outsidePart != null) mapEndGamePartWsDTOToDomain(wsDTO.outsidePart) else null,
        )
    }

}