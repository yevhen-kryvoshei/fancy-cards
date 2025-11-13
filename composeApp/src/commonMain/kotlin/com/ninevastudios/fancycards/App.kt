package com.ninevastudios.fancycards

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.ninevastudios.fancycards.domain.ScreenUtils
import com.ninevastudios.fancycards.presentation.components.FancyBottomBar
import com.ninevastudios.fancycards.presentation.components.FancyNavigation
import com.ninevastudios.fancycards.presentation.components.FancyTopBar
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App(
    screenUtils: ScreenUtils
) {
    MaterialTheme {
        val viewModel = koinViewModel<MainViewModel>()
        Scaffold(
            topBar = {
                FancyTopBar(viewModel)
            },
            bottomBar = {
                FancyBottomBar(viewModel)
            }
        ) { innerPadding ->
            FancyNavigation(viewModel, screenUtils, innerPadding)
        }
    }
}
