package com.ntnlbk.domain.usecase.game

import com.ntnlbk.domain.model.RoomState
import com.ntnlbk.domain.model.endgame.EndGame
import com.ntnlbk.domain.repository.GameRepository

class ApproveEndGameUseCase(private val repository: GameRepository) {
    operator fun invoke(game: RoomState.Game, approvedEndGame: EndGame) = repository.approveEndGame(game, approvedEndGame)
}