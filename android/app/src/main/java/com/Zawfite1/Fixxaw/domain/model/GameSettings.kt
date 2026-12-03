package com.Zawfite1.Fixxaw.domain.model

data class GameSettings(
    val defaultPolarity: Polarity = Polarity.ATTRACT,
    val refractionPreview: Boolean = true,
    val orbSpeed: OrbSpeed = OrbSpeed.STANDARD,
    val colorMarkers: Boolean = false
)
