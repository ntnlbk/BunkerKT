package com.ntnlbk.domain.model

import com.ntnlbk.domain.model.endgame.EndGame

sealed class RoomState {

    object Lobby: RoomState()
    data class Game(
        val code: String,
        val players: List<Player>,
        val gameStage: GameStage,
        val catastropheDescription: String,
        val bunkerDescription: String,
        val bunkerInventory: String,
        val approvedEndGame: EndGame? = null
    ): RoomState()
}