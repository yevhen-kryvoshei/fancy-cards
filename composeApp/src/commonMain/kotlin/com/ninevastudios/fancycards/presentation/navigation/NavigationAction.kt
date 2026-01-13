package com.ninevastudios.fancycards.presentation.navigation

import androidx.navigation.NavOptionsBuilder

sealed interface NavigationAction {
    data class Navigate(
        val destination: Destination,
        val navOptions: NavOptionsBuilder.() -> Unit = {},
        val popUpTo: Destination? = null,
        val isInclusive: Boolean = false
    ) : NavigationAction

    data object NavigateUp : NavigationAction
}
