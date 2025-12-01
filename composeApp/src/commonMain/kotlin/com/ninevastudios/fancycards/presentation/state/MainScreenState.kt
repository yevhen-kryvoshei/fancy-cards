package com.ninevastudios.fancycards.presentation.state

import com.ninevastudios.fancycards.data.Brand
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.navigation.Destination

data class MainScreenState(
    val allUserCards: List<CardWithBrand> = emptyList(),
    val allCardsFiltered: List<CardWithBrand> = emptyList(),
    val favoriteCards: List<CardWithBrand> = emptyList(),
    val allBrands: List<Brand> = emptyList(),
    var currentFavoriteItem: Int = 0,
    var currentScreenTitle: String? = null,
    var currentDestination: Destination = Destination.CarouselScreen,
    var currentSelectedCard: CardWithBrand? = null,
    var isLoadingData: Boolean = false,
    var isNavBarRequired: Boolean = true,
    var isFullBrightnessRequired: Boolean = false,
    var userMessage: String? = null,
    var lastNavIndex: Int = 0,
    var isSaveCardActionRequired: Boolean = false,
    var isSearchActive: Boolean = false,
    var lastSearchedQuery: String? = null
)
