package com.ntnlbk.presentation.dto.model.endgame

import kotlinx.serialization.Serializable

@Serializable
data class EndGameWsDTO(

    val survivors: List<SurvivorEndingWsDTO>,
    val bunkerPart: EndGamePartWsDTO,
    val outsidePart: EndGamePartWsDTO?,
)