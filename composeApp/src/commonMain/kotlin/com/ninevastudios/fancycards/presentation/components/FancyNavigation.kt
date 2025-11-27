package com.ninevastudios.fancycards.presentation.components

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.NavigationAction
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.screen.addcard.AddCardScreen
import com.ninevastudios.fancycards.presentation.screen.carousel.ui.CarouselScreen
import com.ninevastudios.fancycards.presentation.screen.settings.ui.SettingsScreen
import com.ninevastudios.fancycards.presentation.screen.tiles.ui.TilesScreen
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

@Composable
fun FancyNavigation(
    viewModel: MainViewModel,
    addCardViewModel: AddCardViewModel,
    innerPadding: PaddingValues
) {
    val navigator = koinInject<Navigator>()
    val navController = rememberNavController()

    ObserverNavigation(navController, navigator)
    NavHost(
        modifier = Modifier.fillMaxSize(),
        navController = navController,
        startDestination = navigator.startDestination,
    ) {
        navigation<Destination.MainGraph>(
            enterTransition = {
                fadeIn(
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                fadeOut(
                    animationSpec = tween(300)
                )
            },
            startDestination = Destination.CarouselScreen,
        ) {
            composable<Destination.CarouselScreen> {
                CarouselScreen(
                    paddingValues = innerPadding,
                    viewModel = viewModel,
                )
            }
            composable<Destination.TilesScreen> {
                TilesScreen(
                    paddingValues = innerPadding,
                    viewModel = viewModel,
                )
            }
            composable<Destination.SettingsScreen> {
                val args = it.toRoute<Destination.SettingsScreen>()
                SettingsScreen(
                    paddingValues = innerPadding,
                    viewModel = viewModel
                )
            }
            composable<Destination.AddCardScreen> {
                AddCardScreen(
                    paddingValues = innerPadding,
                    viewModel = viewModel,
                    addCardViewModel = addCardViewModel
                )
            }
        }
    }
}

@Composable
private fun ObserverNavigation(
    navController: NavController,
    navigator: Navigator
) {
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(key1 = owner.lifecycle) {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                navigator.navigationActions.collect { action ->
                    when (action) {
                        is NavigationAction.Navigate -> navController.navigate(
                            route = action.destination,
                        ) {
                            action.navOptions(this)
                            if (action.destination == Destination.AddCardScreen) {
                                popUpTo(Destination.TilesScreen) {
                                    inclusive = false
                                }
                            } else {
                                popUpTo(Destination.MainGraph) {
                                    inclusive = true
                                }
                            }
                        }

                        NavigationAction.NavigateUp -> navController.navigateUp()
                    }
                }
            }
        }
    }
}
