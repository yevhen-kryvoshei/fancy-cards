package com.ninevastudios.fancycards.presentation.screen.carousel.state

import com.ninevastudios.fancycards.data.CardWithBrand

data class MainScreenState(
    val allUserCards: List<CardWithBrand> = emptyList(),
    val favoriteCards: List<CardWithBrand> = emptyList(),
    var currentFavoriteItem: Int = 0,
    var currentScreenTitle: String? = null,
    var currentScreenSubtitle: String? = null
)
