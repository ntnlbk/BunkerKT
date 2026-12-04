package com.ntnlbk.presentation.routing

import com.ntnlbk.config.AppConfig
import com.ntnlbk.domain.model.RoomState
import com.ntnlbk.domain.usecase.game.ApproveEndGameUseCase
import com.ntnlbk.domain.usecase.game.EndGameUseCase
import com.ntnlbk.domain.usecase.game.EndVotingUseCase
import com.ntnlbk.domain.usecase.game.StartVotingUseCase
import com.ntnlbk.domain.usecase.player.*
import com.ntnlbk.domain.usecase.room.GetRoomUseCase
import com.ntnlbk.presentation.dto.mapper.EndGameWsDTOMapper
import com.ntnlbk.presentation.dto.mapper.GameDTOMapper
import com.ntnlbk.presentation.dto.model.endgame.slide.EndGamePresentationSlidesBuilder
import com.ntnlbk.presentation.dto.websocket.ClientMessage
import com.ntnlbk.presentation.dto.websocket.ServerMessage
import com.ntnlbk.presentation.dto.websocket.ServerMessage.*
import com.ntnlbk.presentation.dto.websocket.WebSocketManager
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.serialization.json.Json

fun Route.gameGeneralRouting(
    wsManager: WebSocketManager,
    gameDTOMapper: GameDTOMapper,
    getRoomUseCase: GetRoomUseCase,
    setIsAliveTraitUseCase: SetIsAliveTraitUseCase,
    setTraitIsOpenUseCase: SetTraitIsOpenUseCase,
    startVotingUseCase: StartVotingUseCase,
    endVotingUseCase: EndVotingUseCase,
    voteAgainstUseCase: VoteAgainstUseCase,
    setRandomTraitForPlayerUseCase: SetRandomTraitForPlayerUseCase,
    setStringAsTraitForPlayerUseCase: SetStringAsTraitForPlayerUseCase,
    mixTraitForPlayersUseCase: MixTraitForPlayersUseCase,
    endGameUseCase: EndGameUseCase,
    endGameWsDTOMapper: EndGameWsDTOMapper,
    approveEndGameUseCase: ApproveEndGameUseCase,
    endGamePresentationSlidesBuilder: EndGamePresentationSlidesBuilder
) {

    val webSocketJson = Json {
        classDiscriminator = "type"
        ignoreUnknownKeys = true
        isLenient = true
    }

    webSocket("/ws/game/{code}/{nickname}") {
        val roomCode = call.parameters["code"] ?: throw IllegalArgumentException("Missing room code")
        wsManager.addSession(roomCode, this)
        try {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val rawText = frame.readText()

                    val clientMessage = try {
                        webSocketJson.decodeFromString<ClientMessage>(rawText)
                    } catch (e: Exception) {
                        continue
                    }

                    when (clientMessage) {
                        is ClientMessage.ReadyForGameStart -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameState =
                                room.roomState as? RoomState.Game
                                    ?: throw IllegalArgumentException(
                                        "Game has not started yet"
                                    )

                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameState)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        ClientMessage.StartGame -> {
                            // ignore
                        }

                        is ClientMessage.UpdatePlayerIsAlive -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = setIsAliveTraitUseCase(
                                room.roomState as RoomState.Game,
                                clientMessage.nickname,
                                clientMessage.isAlive
                            )
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        is ClientMessage.UpdatePlayerTrait -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = setTraitIsOpenUseCase(
                                room.roomState as RoomState.Game,
                                clientMessage.nickname,
                                clientMessage.traitName,
                                clientMessage.isOpen
                            )
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        ClientMessage.EndVoting -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = endVotingUseCase(room.roomState as RoomState.Game)
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        ClientMessage.StartVoting -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = startVotingUseCase(room.roomState as RoomState.Game)
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        is ClientMessage.VoteAgainst -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = voteAgainstUseCase(
                                room.roomState as RoomState.Game,
                                clientMessage.nickname,
                                clientMessage.targetNickname
                            )
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        is ClientMessage.SetRandomTraitForPlayer -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = setRandomTraitForPlayerUseCase(
                                room.roomState as RoomState.Game,
                                clientMessage.nickname,
                                clientMessage.traitName
                            )
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        is ClientMessage.SetStringAsTraitValueForPlayer -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = setStringAsTraitForPlayerUseCase(
                                room.roomState as RoomState.Game,
                                clientMessage.nickname,
                                clientMessage.traitName,
                                clientMessage.value
                            )
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        is ClientMessage.MixTraitForPlayers -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val gameStateUpdated = mixTraitForPlayersUseCase(
                                room.roomState as RoomState.Game,
                                clientMessage.traitName,
                                clientMessage.nicknames
                            )
                            val response: ServerMessage = GameState(
                                gameDTOMapper.mapDomainGameStateToGameStateDTO(gameStateUpdated)
                            )
                            wsManager.broadcast(roomCode, response)
                        }

                        is ClientMessage.EndGameGenerate -> {
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            if (AppConfig.aiEndgameEnabled){
                                val final = endGameUseCase(room.roomState as RoomState.Game, AppConfig.aiImagesEnabled)
                                val response: ServerMessage = EndGameGeneratedDraft(
                                    endGameWsDTOMapper.mapEndGameDomainToEndGameWsDTO(final)
                                )
                                wsManager.broadcast(roomCode, response)
                            } else {
                                println("AI generated endgame is disabled in ENV")
                            }
                        }

                        is ClientMessage.EndGameDraftApproved -> {
                            val finalApproved = clientMessage.endGame
                            val room = getRoomUseCase(roomCode)
                                ?: throw IllegalArgumentException("Unknown room code $roomCode")
                            val updatedRoomState = approveEndGameUseCase(
                                room.roomState as RoomState.Game,
                                endGameWsDTOMapper.mapEndGameWsDTOToDomain(finalApproved)
                            )
                            val response: ServerMessage = EndGameApproved(
                                endGamePresentationSlidesBuilder.buildPresentationSlides(
                                    updatedRoomState.approvedEndGame ?: throw Exception("Approved endgame not found")
                                )
                            )
                            wsManager.broadcast(roomCode, response)
                        }
                        is ClientMessage.ShowEndGameTextSlide -> {
                            val msg: ServerMessage = EndGameTextSlide(clientMessage.slide)
                            wsManager.broadcast(roomCode, msg)
                        }

                        is ClientMessage.ShowEndGameImageSlide -> {
                            val msg: ServerMessage = EndGameImageSlide(clientMessage.slide)
                            wsManager.broadcast(roomCode, msg)
                        }
                    }
                }
            }
        } finally {
            wsManager.removeSession(roomCode, this)
        }

    }
}