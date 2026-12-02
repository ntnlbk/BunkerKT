package com.ntnlbk.presentation.dto.model.endgame

import kotlinx.serialization.Serializable

@Serializable
data class EndGamePartWsDTO(
    val events: List<EndGameEventWsDTO>,
)
