package com.ntnlbk.presentation.dto.model.endgame.slide

import kotlinx.serialization.Serializable

@Serializable
data class ImageSlide(
    val imageURL: String? = null,
    val name: String,
    val description: String,
    val epilogue: String,
)
