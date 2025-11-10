package com.ninevastudios.fancycards.presentation.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed interface Destination {
    @Serializable
    data object MainGraph : Destination

    @Serializable
    data object CarouselScreen : Destination

    @Serializable
    data object TilesScreen : Destination

    @Serializable
    data object SettingsScreen : Destination
}
