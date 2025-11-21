package com.ninevastudios.fancycards.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Destination {
    @Serializable
    data object MainGraph : Destination

    @Serializable
    data object CarouselScreen : Destination

    @Serializable
    data object TilesScreen : Destination

    @Serializable
    data object DetailsScreen : Destination

    @Serializable
    data object SettingsScreen : Destination

    @Serializable
    data object AddCardScreen : Destination
}
