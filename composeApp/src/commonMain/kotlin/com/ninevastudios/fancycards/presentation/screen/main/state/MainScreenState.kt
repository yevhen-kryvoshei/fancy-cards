package com.ninevastudios.fancycards.presentation.screen.main.state

import com.ninevastudios.fancycards.data.CardWithBrand

data class MainScreenState(
    val cards: List<CardWithBrand> = emptyList()
)
