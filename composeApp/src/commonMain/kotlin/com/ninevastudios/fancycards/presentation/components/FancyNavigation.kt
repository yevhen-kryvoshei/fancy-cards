package com.ninevastudios.fancycards.presentation.components

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.NavigationAction
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.navigation.toDestination
import com.ninevastudios.fancycards.presentation.screen.addcard.BrandSelectionScreen
import com.ninevastudios.fancycards.presentation.screen.addcard.CardConfirmationScreen
import com.ninevastudios.fancycards.presentation.screen.addcard.ScanCardScreen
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
        navigation<Destination.Route.Main>(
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
            startDestination = Destination.Screen.Carousel,
        ) {
            composable<Destination.Screen.Carousel> {
                CarouselScreen(
                    paddingValues = innerPadding,
                    viewModel = viewModel,
                )
            }
            composable<Destination.Screen.Tiles> {
                TilesScreen(
                    paddingValues = innerPadding,
                    viewModel = viewModel,
                )
            }
            composable<Destination.Screen.Settings> {
//                val args = it.toRoute<Destination.Screen.Settings>()
                SettingsScreen(
                    paddingValues = innerPadding,
                    viewModel = viewModel
                )
            }
        }
        navigation<Destination.Route.AddCard>(
            startDestination = Destination.Screen.BrandSelection
        ) {
            composable<Destination.Screen.BrandSelection> {
                BrandSelectionScreen(
                    paddingValues = innerPadding,
                    mainViewModel = viewModel,
                    addCardViewModel = addCardViewModel
                )
            }
            composable<Destination.Screen.ScanCard> {
                ScanCardScreen(
                    paddingValues = innerPadding,
                    mainViewModel = viewModel,
                    addCardViewModel = addCardViewModel,
                )
            }
            composable<Destination.Screen.CardConfirmation> {
                CardConfirmationScreen(
                    paddingValues = innerPadding,
                    mainViewModel = viewModel,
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
                            popUpTo(action.popUpTo.toString()) {
                                inclusive = action.isInclusive
                            }
                        }

                        NavigationAction.NavigateUp -> navController.navigateUp()
                    }
                }
            }
        }
    }
    val navBackStackEntries by navController.currentBackStackEntryAsState()
    LaunchedEffect(navBackStackEntries) {
        val route = navBackStackEntries?.destination?.route
        navigator.rememberCurrentDestination(route.toDestination())
    }
}
