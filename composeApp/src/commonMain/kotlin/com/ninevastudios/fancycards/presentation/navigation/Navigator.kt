package com.ninevastudios.fancycards.presentation.navigation

import androidx.navigation.NavOptionsBuilder
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

interface Navigator {
    val startDestination: Destination
    val navigationActions: Flow<NavigationAction>
    val currentDestination: Destination
    suspend fun navigate(
        destination: Destination,
        navOptions: NavOptionsBuilder.() -> Unit = {}
    )

    suspend fun navigateUp()
}

class DefaultNavigator(
    override val startDestination: Destination
) : Navigator {
    private val _navigationActions = Channel<NavigationAction>()
    override val navigationActions = _navigationActions.receiveAsFlow()

    private var _currentDestination: Destination = Destination.CarouselScreen
    override val currentDestination = _currentDestination

    override suspend fun navigate(
        destination: Destination,
        navOptions: NavOptionsBuilder.() -> Unit
    ) {
        if (_currentDestination != destination) {
            _currentDestination = destination
            _navigationActions.send(
                NavigationAction.Navigate(
                    destination = destination,
                    navOptions = navOptions,
                )
            )
        }
    }

    override suspend fun navigateUp() {
        _currentDestination = Destination.MainGraph
        _navigationActions.send(NavigationAction.NavigateUp)
    }

}
