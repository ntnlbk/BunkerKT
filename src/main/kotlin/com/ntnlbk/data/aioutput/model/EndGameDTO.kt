package com.ntnlbk.data.aioutput.model

import kotlinx.serialization.Serializable

@Serializable
data class EndGameDTO(
    val survivors: List<SurvivorEndingDTO>,
    val bunkerPart: EndGamePartDTO,
    val outsidePart: EndGamePartDTO?,
)
