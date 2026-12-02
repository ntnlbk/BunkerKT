package com.ntnlbk.data.aioutput.model

import kotlinx.serialization.Serializable

@Serializable
data class SurvivorEndingDTO(
    val description: String,
    val playerName: String,
    val epilogue: String,
    val artUrl: String?,
)
