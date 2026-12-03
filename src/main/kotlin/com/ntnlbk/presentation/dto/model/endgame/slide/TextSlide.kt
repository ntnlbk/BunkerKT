package com.ntnlbk.presentation.dto.model.endgame.slide

import kotlinx.serialization.Serializable

@Serializable
data class TextSlide(
    val title: String,
    val description: String,
)
