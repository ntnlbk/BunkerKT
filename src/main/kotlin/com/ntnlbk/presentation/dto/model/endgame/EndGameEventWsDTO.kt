package com.ntnlbk.presentation.dto.model.endgame

import kotlinx.serialization.Serializable

@Serializable
data class EndGameEventWsDTO(

    val title: String,
    val eventDescription: String
)
