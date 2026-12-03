package com.ntnlbk.presentation.dto.model.endgame.slide

import com.ntnlbk.domain.model.endgame.EndGame

class EndGamePresentationSlidesBuilder {
    fun buildPresentationSlides(endGame: EndGame): EndGamePresentation {
        return EndGamePresentation(
            textSlides = buildList {
                addAll(
                    listOf(TextSlide(
                        title = "BUNKER ENDGAME",
                        description = "Lets see if you survived..."
                    ) )
                )
                endGame.bunkerPart.events.mapTo(this) {
                    TextSlide(
                        title = it.title, description = it.eventDescription
                    )
                }
                addAll(if (endGame.outsidePart != null) endGame.outsidePart.events.map {
                    TextSlide(
                        title = it.title, description = it.eventDescription
                    )
                } else listOf())
            },
            imgSlides = endGame.survivors.map {
                ImageSlide(
                    imageURL = it.artUrl,
                    name = it.playerName,
                    description = it.description,
                    epilogue = it.epilogue
                )
            }
        )
    }
}