@file:OptIn(ExperimentalMaterial3Api::class)

package com.ninevastudios.fancycards.presentation.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.state.TextMessage
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

@Composable
fun FancyTopBar(
    viewModel: MainViewModel,
    addCardViewModel: AddCardViewModel
) {
    val mainUiState by viewModel.uiState.collectAsStateWithLifecycle()
    val addCardUiState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    val title = mainUiState.currentScreenTitle.orEmpty()
    var currentTitle by remember { mutableStateOf(title) }
    val targetDestination = mainUiState.currentDestination
    val currentSelectedCard = mainUiState.currentSelectedCard
    currentTitle = if (mainUiState.isSearchActive) "" else title
    TopAppBar(
        title = {
            Text(
                text = currentTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
        },
        navigationIcon = {
            when (targetDestination) {
                Destination.Screen.Details -> {
                    CloseAction { viewModel.closeDetailsScreen() }
                }

                Destination.Screen.BrandSelection,
                Destination.Screen.ScanCard,
                Destination.Screen.CardConfirmation -> {
                    BackAction { viewModel.goBack() }
                }

                else -> {}
            }
        },
        actions = {
            when (targetDestination) {
                Destination.Screen.Tiles, Destination.Screen.BrandSelection -> {
                    SearchCardAction(viewModel)
                }

                Destination.Screen.Details -> {
                    if (currentSelectedCard != null) {
                        EditCardAction(currentSelectedCard, viewModel)
                        DeleteCardAction(currentSelectedCard, viewModel)
                    }
                }

                Destination.Screen.CardConfirmation -> {
                    val cardState by addCardViewModel.uiState.collectAsStateWithLifecycle()
                    SaveCardAction(
                        addCardViewModel
                    ) {
                        with(cardState) {
                            if (currentCardBrand != null) {
                                viewModel.addCardWithExistingBrand(
                                    currentCardName,
                                    currentCardNumber,
                                    currentCardBrand
                                )
                                addCardViewModel.resetCurrentData()
                            } else if (currentCardColor != null) {
                                viewModel.addCardWithoutBrand(
                                    currentCardName,
                                    currentCardNumber,
                                    currentCardColor
                                )
                                addCardViewModel.resetCurrentData()
                            } else {
                                viewModel.sendEvent(TextMessage.ERROR_NO_CARD_STYLE)
                            }
                        }
                    }
                }

                else -> {
                }
            }
        }
    )
}
