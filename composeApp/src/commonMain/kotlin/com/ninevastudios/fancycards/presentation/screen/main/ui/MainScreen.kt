package com.ninevastudios.fancycards.presentation.screen.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    paddingValues: PaddingValues
) {
    val viewModel = koinViewModel<MainViewModel>()
    Column(
        modifier = Modifier
            .background(Color.DarkGray)
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        FavoriteCardsList(viewModel, paddingValues)
    }
}

@Composable
fun FavoriteCardsList(
    viewModel: MainViewModel,
    paddingValues: PaddingValues
) {
    viewModel.getDefaultUserCards()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userCards = viewModel.uiState.collectAsStateWithLifecycle().value.cards

    FancyCard(uiState)
}
