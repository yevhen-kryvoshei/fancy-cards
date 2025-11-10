package com.ninevastudios.fancycards

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pages
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewCozy
import androidx.compose.material.icons.outlined.Pages
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewCozy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.ninevastudios.fancycards.presentation.screen.carousel.components.AnimatedTitles
import com.ninevastudios.fancycards.presentation.screen.carousel.ui.CarouselScreen
import com.ninevastudios.fancycards.presentation.screen.settings.ui.SettingsScreen
import com.ninevastudios.fancycards.presentation.screen.tiles.ui.TilesScreen
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    MaterialTheme {
        val viewModel = koinViewModel<MainViewModel>()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val title = uiState.currentScreenTitle.orEmpty()
        val subTitle = uiState.currentScreenSubtitle.orEmpty()
        var barsBackgroundColor by remember { mutableStateOf(Color.White.copy(0.8f)) }
        val navController = rememberNavController()
        val navigator = koinInject<Navigator>()

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        AnimatedTitles(
                            title,
                            subTitle,
                            uiState.currentScreenTitle.orEmpty()
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = barsBackgroundColor,
                        titleContentColor = Color.DarkGray.copy(alpha = 0.9f)
                    ),
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = barsBackgroundColor
                ) {
                    var selectedItemIndex by remember {
                        mutableStateOf(0)
                    }
                    getNavigationItemsList(viewModel).forEachIndexed { index, item ->
                        NavigationBarItem(
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = barsBackgroundColor
                            ),
                            selected = selectedItemIndex == index,
                            onClick = {
                                selectedItemIndex = index
                                item.onClickedAction.invoke()
                            },
                            icon = {
                                Icon(
                                    imageVector =
                                        if (selectedItemIndex == index) {
                                            item.selectedIcon
                                        } else {
                                            item.unselectedIcon
                                        },
                                    contentDescription = ""
                                )

                            },
                            label = {
                                Text(
                                    text = item.label
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            ObserverNavigation(navController, navigator)

            NavHost(
                navController = navController,
                startDestination = navigator.startDestination,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(700),
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(700),
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(700),
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(700),
                    )
                }
            ) {
                navigation<Destination.MainGraph>(
                    startDestination = Destination.CarouselScreen
                ) {
                    composable<Destination.CarouselScreen> {
                        CarouselScreen(innerPadding) { card ->
                            viewModel.setToolbarTitles(
                                title = card.brand.name,
                                subTitle = card.card.number
                            )
                        }
                    }
                    composable<Destination.TilesScreen> {
                        TilesScreen(
                            paddingValues = innerPadding,
                            onTitleChangedAction = {
                                viewModel.setToolbarTitles("All Cards")
                            },
                            onCardSelectedAction = {}
                        )
                    }
                    composable<Destination.SettingsScreen> {
                        val args = it.toRoute<Destination.SettingsScreen>()
                        SettingsScreen(innerPadding) {
                            viewModel.setToolbarTitles("Settings")
                        }
                    }
                }
            }
        }
    }
}

private fun getNavigationItemsList(
    viewModel: MainViewModel
): List<NavigationItem> {
    val itemsList = mutableListOf<NavigationItem>()
    itemsList.apply {
        add(
            NavigationItem(
                label = "Favorites",
                unselectedIcon = Icons.Outlined.Pages,
                selectedIcon = Icons.Filled.Pages,
                onClickedAction = { viewModel.goToCarouselScreen() }
            )
        )
        add(
            NavigationItem(
                label = "All Cards",
                unselectedIcon = Icons.Outlined.ViewCozy,
                selectedIcon = Icons.Filled.ViewCozy,
                onClickedAction = { viewModel.goToTilesScreen() }
            )
        )
        add(
            NavigationItem(
                label = "Settings",
                unselectedIcon = Icons.Outlined.Settings,
                selectedIcon = Icons.Filled.Settings,
                onClickedAction = { viewModel.goToSettingsScreen() }
            )
        )
    }
    return itemsList
}

private data class NavigationItem(
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val onClickedAction: () -> Unit
)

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
                            route = action.destination,
                        ) {
                            action.navOptions(this)
                            popUpTo(Destination.MainGraph) {
                                inclusive = true
                            }
                        }

                        NavigationAction.NavigateUp -> navController.navigateUp()
                    }
                }
            }
        }
    }
}
