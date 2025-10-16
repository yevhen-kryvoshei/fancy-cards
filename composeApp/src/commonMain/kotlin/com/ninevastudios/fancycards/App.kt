package com.ninevastudios.fancycards

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.ninevastudios.fancycards.presentation.screen.detail.ui.DetailScreen
import com.ninevastudios.fancycards.presentation.screen.main.ui.MainScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    MaterialTheme {
        Scaffold { innerPadding ->
            val navController = rememberNavController()
            val navigator = koinInject<Navigator>()
            ObserverNavigation(navController, navigator)

            NavHost(
                navController = navController,
                startDestination = navigator.startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                navigation<Destination.MainGraph>(
                    startDestination = Destination.MainScreen
                ) {
                    composable<Destination.MainScreen> {
                        MainScreen(innerPadding)
                    }
                    composable<Destination.DetailScreen> {
                        val args = it.toRoute<Destination.DetailScreen>()
                        DetailScreen(args.selectedCardId)
                    }
                }
            }
        }
    }
}

@Composable
fun ObserverNavigation(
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
                            action.destination
                        ) {
                            action.navOptions(this)
                        }
                        NavigationAction.NavigateUp -> navController.navigateUp()
                    }
                }
            }
        }
    }
}
