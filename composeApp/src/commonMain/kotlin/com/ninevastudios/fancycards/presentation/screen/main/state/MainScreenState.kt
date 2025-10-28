package com.ninevastudios.fancycards.presentation.screen.main.state

import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.data.sensor.RotationData

data class MainScreenState(
    val cards: List<CardWithBrand> = emptyList(),
    val currentFavoriteItem: Int = 0
)
