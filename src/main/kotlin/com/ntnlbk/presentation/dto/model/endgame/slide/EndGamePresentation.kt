package com.ntnlbk.presentation.dto.model.endgame.slide

import kotlinx.serialization.Serializable

@Serializable
data class EndGamePresentation(
    val textSlides: List<TextSlide>,
    val imgSlides: List<ImageSlide>
)
