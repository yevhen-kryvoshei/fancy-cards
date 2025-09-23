package com.ninevastudios.fancycards.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Destination {
    @Serializable
    data object MainGraph: Destination

    @Serializable
    data object MainScreen: Destination

    @Serializable
    data class DetailScreen(val selectedCardId: Long): Destination
}