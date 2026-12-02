package com.ntnlbk.domain.model.endgame

data class EndGame(
    val survivors: List<SurvivorEnding>,
    val bunkerPart: EndGamePart,
    val outsidePart: EndGamePart?,
)

fun EndGame.withSurvivorArt(playerName: String, artUrl: String?): EndGame =
    copy(
        survivors = survivors.map { survivor ->
            if (survivor.playerName == playerName) {
                survivor.copy(artUrl = artUrl)
            } else {
                survivor
            }
        }
    )
