package com.ntnlbk.presentation.dto.websocket

import com.ntnlbk.domain.model.PlayerTraitName
import com.ntnlbk.presentation.dto.model.GameStateDTO
import com.ntnlbk.presentation.dto.model.endgame.EndGameWsDTO
import com.ntnlbk.presentation.dto.model.endgame.slide.EndGamePresentation
import com.ntnlbk.presentation.dto.model.endgame.slide.ImageSlide
import com.ntnlbk.presentation.dto.model.endgame.slide.TextSlide
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface ClientMessage {
    @Serializable
    @SerialName("START_GAME")
    data object StartGame : ClientMessage

    @Serializable
    @SerialName("READY_FOR_GAME_START")
    data object ReadyForGameStart : ClientMessage

    @Serializable
    @SerialName("UPDATE_PLAYER_IS_ALIVE")
    data class UpdatePlayerIsAlive(
        val nickname: String,
        val isAlive: Boolean,
    ) : ClientMessage

    @Serializable
    @SerialName("UPDATE_PLAYER_TRAIT_VISIBILITY")
    data class UpdatePlayerTrait(
        val nickname: String,
        val traitName: PlayerTraitName,
        val isOpen: Boolean,
    ) : ClientMessage

    @Serializable
    @SerialName("START_VOTING")
    data object StartVoting : ClientMessage

    @Serializable
    @SerialName("END_VOTING")
    data object EndVoting : ClientMessage

    @Serializable
    @SerialName("VOTE")
    data class VoteAgainst(
        val nickname: String,
        val targetNickname: String,
    ) : ClientMessage

    @Serializable
    @SerialName("SET_RANDOM_TRAIT_FOR_PLAYER")
    data class SetRandomTraitForPlayer(
        val nickname: String,
        val traitName: PlayerTraitName,
    ) : ClientMessage

    @Serializable
    @SerialName("SET_STRING_AS_TRAIT_VALUE_FOR_PLAYER")
    data class SetStringAsTraitValueForPlayer(
        val nickname: String,
        val traitName: PlayerTraitName,
        val value: String,
    ) : ClientMessage

    @Serializable
    @SerialName("MIX_TRAIT_FOR_PLAYERS")
    data class MixTraitForPlayers(
        val traitName: PlayerTraitName, val nicknames: List<String>
    ) : ClientMessage

    @Serializable
    @SerialName("ENDGAME_GENERATE")
    data class EndGameGenerate(
        val generateArts: Boolean = true,
    ) : ClientMessage

    @Serializable
    @SerialName("ENDGAME_DRAFT_APPROVED")
    data class EndGameDraftApproved(
        val endGame: EndGameWsDTO
    ) : ClientMessage
    @Serializable
    @SerialName("SHOW_ENDGAME_TEXT_SLIDE")
    data class ShowEndGameTextSlide(
        val slide: TextSlide
    ) : ClientMessage

    @Serializable
    @SerialName("SHOW_ENDGAME_IMAGE_SLIDE")
    data class ShowEndGameImageSlide(
        val slide: ImageSlide
    ) : ClientMessage
}

@Serializable
sealed interface ServerMessage {
    @Serializable
    @SerialName("GAME_STARTED")
    data object GameStarted : ServerMessage

    @Serializable
    @SerialName("GAME_STATE")
    data class GameState(
        val gameState: GameStateDTO
    ) : ServerMessage

    @Serializable
    @SerialName("ENDGAME_GENERATED_DRAFT")
    data class EndGameGeneratedDraft(
        val endGame: EndGameWsDTO
    ) : ServerMessage
    @Serializable
    @SerialName("ENDGAME_APPROVED")
    data class EndGameApproved(
        val presentation: EndGamePresentation
    ) : ServerMessage

    @Serializable
    @SerialName("ENDGAME_TEXT_SLIDE")
    data class EndGameTextSlide(
        val slide: TextSlide
    ) : ServerMessage

    @Serializable
    @SerialName("ENDGAME_IMAGE_SLIDE")
    data class EndGameImageSlide(
        val slide: ImageSlide
    ) : ServerMessage


}