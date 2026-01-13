package com.ninevastudios.fancycards.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Destination {

    sealed interface Route : Destination {
        @Serializable
        data object Main : Route

        @Serializable
        data object AddCard : Route
    }

    sealed interface Screen : Destination {
        @Serializable
        data object Carousel : Screen

        @Serializable
        data object Tiles : Screen

        @Serializable
        data object Details : Screen

        @Serializable
        data object Settings : Screen

        @Serializable
        data object BrandSelection : Screen

        @Serializable
        data object ScanCard : Screen

        @Serializable
        data object CardConfirmation : Screen
    }

    data object Unknown : Destination
}

fun String?.toDestination(): Destination {
    return when (this) {
        "Main" -> Destination.Route.Main
        "AddCard" -> Destination.Route.AddCard
        "Carousel" -> Destination.Screen.Carousel
        "Tiles" -> Destination.Screen.Tiles
        "Details" -> Destination.Screen.Details
        "Settings" -> Destination.Screen.Settings
        "BrandSelection" -> Destination.Screen.BrandSelection
        "ScanCard" -> Destination.Screen.ScanCard
        "CardConfirmation" -> Destination.Screen.CardConfirmation
        else -> Destination.Unknown
    }
}
