package com.ninevastudios.fancycards.presentation.screen.main.state

import com.ninevastudios.fancycards.data.CardWithBrand

data class MainScreenState(
    val allUserCards: List<CardWithBrand> = emptyList(),
    val favoriteCards: List<CardWithBrand> = emptyList(),
    val currentFavoriteItem: Int = 0
)
