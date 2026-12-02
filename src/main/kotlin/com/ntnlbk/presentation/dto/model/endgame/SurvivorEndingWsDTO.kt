package com.ntnlbk.presentation.dto.model.endgame

import kotlinx.serialization.Serializable

@Serializable
data class SurvivorEndingWsDTO(
    val description: String,
    val playerName: String,
    val epilogue: String,
    val artUrl: String?,
)
