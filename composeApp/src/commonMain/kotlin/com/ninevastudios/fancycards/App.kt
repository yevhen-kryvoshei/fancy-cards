package com.ninevastudios.fancycards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pages
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewCompactAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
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
        val defaultTitle = "Fancy Cards"
        var title by remember { mutableStateOf(defaultTitle) }
        var number by remember { mutableStateOf("") }
        var topBarBackgroundColor by remember { mutableStateOf(Color.White) }
        var showList by remember { mutableStateOf(false) }
        Scaffold(
            topBar = {
                TopAppBar(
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
                        containerColor = Color.LightGray.copy(alpha = 0.4f),
                        titleContentColor = Color.DarkGray.copy(alpha = 0.9f)
                    )
                )
            },
            bottomBar = {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .height(80.dp)
                        .background(Color.LightGray.copy(alpha = 0.4f)),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MenuButton(Icons.Default.Pages, "Page", this) {
                        showList = false
                    }
                    MenuButton(Icons.Default.ViewCompactAlt, "List", this) {
                        showList = true
                        title = it
                    }
                    MenuButton(Icons.Default.Settings, "Settings", this) {
                        title = it
                    }
                }
            }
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
                        MainScreen(innerPadding, showList) {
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
private fun MenuButton(
    icon: ImageVector,
    label: String,
    scope: RowScope,
    onClickAction: (String) -> Unit
) {
    scope.apply {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = { onClickAction.invoke("Your Cards") }),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                modifier = Modifier.padding(top = 8.dp),
                imageVector = icon,
                contentDescription = "",
                tint = Color.DarkGray
            )
            Text(
                text = label
            )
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
