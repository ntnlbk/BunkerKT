package com.ntnlbk.data.aioutput.model

import kotlinx.serialization.Serializable

@Serializable
data class EndGamePartDTO(
    val events: List<EndGameEventDTO>,
)
