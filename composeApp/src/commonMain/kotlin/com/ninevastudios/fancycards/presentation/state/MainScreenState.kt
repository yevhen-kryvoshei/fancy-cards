package com.ninevastudios.fancycards.presentation.state

import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.navigation.Destination

data class MainScreenState(
    val allUserCards: List<CardWithBrand> = emptyList(),
    val favoriteCards: List<CardWithBrand> = emptyList(),
    var currentFavoriteItem: Int = 0,
    var currentScreenTitle: String? = null,
    var currentDestination: Destination = Destination.CarouselScreen,
    var currentSelectedCard: CardWithBrand? = null,
    var isNavBarRequired: Boolean = true,
    var isFullBrightnessRequired: Boolean = false,
    var userMessage: String? = null,
    var lastNavIndex: Int = 0
)
