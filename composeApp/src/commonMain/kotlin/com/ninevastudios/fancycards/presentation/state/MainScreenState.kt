package com.ninevastudios.fancycards.presentation.state

import com.ninevastudios.fancycards.data.Brand
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.navigation.Destination

data class MainScreenState(
    val allUserCards: List<CardWithBrand> = emptyList(),
    val allCardsFiltered: List<CardWithBrand> = emptyList(),
    val favoriteCards: List<CardWithBrand> = emptyList(),
    val allBrands: List<Brand> = emptyList(),
    val currentFavoriteItem: Int = 0,
    val currentScreenTitle: String? = null,
    val currentDestination: Destination = Destination.CarouselScreen,
    val currentSelectedCard: CardWithBrand? = null,
    val isLoadingData: Boolean = false,
    val isNavBarRequired: Boolean = true,
    val isFullBrightnessRequired: Boolean = false,
    val userMessage: String? = null,
    val lastNavIndex: Int = 0,
    val isSaveCardActionRequired: Boolean = false,
    val isSearchActive: Boolean = false,
    val lastSearchedQuery: String? = null
)
