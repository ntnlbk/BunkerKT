package com.ntnlbk.data.aioutput

import com.ntnlbk.data.aioutput.model.EndGameDTO
import com.ntnlbk.data.aioutput.model.EndGameEventDTO
import com.ntnlbk.data.aioutput.model.EndGamePartDTO
import com.ntnlbk.data.aioutput.model.SurvivorEndingDTO
import com.ntnlbk.domain.model.endgame.EndGame
import com.ntnlbk.domain.model.endgame.EndGameEvent
import com.ntnlbk.domain.model.endgame.EndGamePart
import com.ntnlbk.domain.model.endgame.SurvivorEnding

class EndGameDTOMapper() {

    private fun mapEndGameEventDTOtoEndGameEventDomainModel(event: EndGameEventDTO): EndGameEvent {
        return EndGameEvent(
            title = event.title,
            eventDescription = event.eventDescription
        )
    }

    private fun mapEndGamePartDTOToEndGamePartDomainModel(part: EndGamePartDTO): EndGamePart {
        return EndGamePart(
            events = part.events.map { mapEndGameEventDTOtoEndGameEventDomainModel(it) }
        )
    }

    private fun mapSurvivorEndingDTOToSurvivorEndingDomainModel(survivorEnding: SurvivorEndingDTO): SurvivorEnding {
        return SurvivorEnding(
            description = survivorEnding.description,
            playerName = survivorEnding.playerName,
            epilogue = survivorEnding.epilogue,
            artUrl = survivorEnding.artUrl,
        )
    }

    fun mapEndGameDTOToEndGameEventDomainModel(endGame: EndGameDTO): EndGame {
        return EndGame(
            survivors = endGame.survivors.map { mapSurvivorEndingDTOToSurvivorEndingDomainModel(it) },
            bunkerPart = mapEndGamePartDTOToEndGamePartDomainModel(endGame.bunkerPart),
            outsidePart = if (endGame.outsidePart != null) mapEndGamePartDTOToEndGamePartDomainModel(endGame.outsidePart) else null,
        )
    }

}