package com.ntnlbk.data.aioutput.model

import kotlinx.serialization.Serializable

@Serializable
data class EndGameEventDTO(
    val title: String,
    val eventDescription: String
)
