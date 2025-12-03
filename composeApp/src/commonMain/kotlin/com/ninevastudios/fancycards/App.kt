package com.ninevastudios.fancycards

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.domain.ScreenUtils
import com.ninevastudios.fancycards.presentation.components.AddCardAction
import com.ninevastudios.fancycards.presentation.components.FancyBottomBar
import com.ninevastudios.fancycards.presentation.components.FancyNavigation
import com.ninevastudios.fancycards.presentation.components.FancyTopBar
import com.ninevastudios.fancycards.presentation.components.UiMessageBar
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App(
    screenUtils: ScreenUtils
) {
    val viewModel = koinViewModel<MainViewModel>()
    val addCardViewModel = koinViewModel<AddCardViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState.isFullBrightnessRequired) {
        screenUtils.setMaxScreenBrightness()
    } else {
        screenUtils.setNormalBrightness()
    }
    MaterialTheme {
        Scaffold(
            topBar = {
                FancyTopBar(viewModel, addCardViewModel)
            },
            floatingActionButton = {
                when (uiState.currentDestination) {
                    Destination.TilesScreen -> {
                        AddCardAction {
                            viewModel.goToAddCardScreen()
                        }
                    }

                    else -> {}
                }
            },
            bottomBar = {
                FancyBottomBar(viewModel)
            }
        ) { innerPadding ->
            val snackBarHostState = remember { SnackbarHostState() }
            FancyNavigation(viewModel, addCardViewModel, innerPadding)
            UiMessageBar(snackBarHostState, viewModel, innerPadding)
        }
    }
}
