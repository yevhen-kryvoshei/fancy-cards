package com.ninevastudios.fancycards

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    MaterialTheme {
        var title by remember { mutableStateOf("Fancy Cards") }
        var number by remember { mutableStateOf("") }
        var topBarBackgroundColor by remember { mutableStateOf(Color.White) }

        Scaffold(
            topBar = { TopAppBar(
                title = {
                    val annotatedTitle = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                color = Color.DarkGray.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Bold,
                                fontSize = MaterialTheme.typography.headlineMedium.fontSize
                            )
                        ) {
                            append(title)
                        }
                        append("\n")
                        withStyle(
                            style = SpanStyle(
                                color = Color.DarkGray.copy(alpha = 0.7f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = MaterialTheme.typography.headlineSmall.fontSize
                            )
                        ) {
                            append(number)
                        }
                    }
                    Text(
                        text = annotatedTitle,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarBackgroundColor,
                    titleContentColor = Color.DarkGray.copy(alpha = 0.9f)
                )
            ) }
        ) { innerPadding ->
            val navController = rememberNavController()
            val navigator = koinInject<Navigator>()
            ObserverNavigation(navController, navigator)

            NavHost(
                navController = navController,
                startDestination = navigator.startDestination,
            ) {
                navigation<Destination.MainGraph>(
                    startDestination = Destination.MainScreen
                ) {
                    composable<Destination.MainScreen> {
                        MainScreen(innerPadding) {
                            title = it.brand.name
                            number = it.card.number
                            topBarBackgroundColor = Color(it.brand.accentColor).copy(alpha = 0.4f)
                        }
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
