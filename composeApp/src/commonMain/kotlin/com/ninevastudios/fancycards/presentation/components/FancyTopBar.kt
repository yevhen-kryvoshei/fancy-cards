@file:OptIn(ExperimentalMaterial3Api::class)

package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

@Composable
fun FancyTopBar(
    viewModel: MainViewModel,
    addCardViewModel: AddCardViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val title = uiState.currentScreenTitle.orEmpty()
    val targetDestination = uiState.currentDestination
    val currentSelectedCard = uiState.currentSelectedCard
    TopAppBar(
        modifier = Modifier.height(120.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                letterSpacing = TextUnit(1.2f, TextUnitType.Sp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color.DarkGray.copy(alpha = 0.9f)
        ),
        navigationIcon = {
            when (targetDestination) {
                Destination.DetailsScreen -> {
                    CloseAction { viewModel.closeDetailsScreen() }
                }

                Destination.AddCardScreen -> {
                    BackAction { viewModel.goBack() }
                }

                else -> {}
            }
        },
        actions = {
            when (targetDestination) {
                Destination.TilesScreen -> {
                    SearchCardAction(viewModel)
                }

                Destination.DetailsScreen -> {
                    if (currentSelectedCard != null) {
                        EditCardAction(currentSelectedCard, viewModel)
                        DeleteCardAction(currentSelectedCard, viewModel)
                    }
                }

                Destination.AddCardScreen -> {
                    println("MY_LOG --- FancyNavigation -- Destination.AddCardScreen")
                    if (uiState.isSaveCardActionRequired) {
                        val cardState by addCardViewModel.uiState.collectAsStateWithLifecycle()
                        SaveCardAction {
                            with(cardState) {
                                when {
                                    currentCardName.isNullOrEmpty() -> {
                                        viewModel.showUserMessage("Can't save card without name")
                                    }

                                    currentCardNumber.isNullOrEmpty() -> {
                                        viewModel.showUserMessage("Can't save card without number")
                                    }

                                    else -> {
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
                                            viewModel.showUserMessage("Can't save card without brand or style")
                                        }
                                    }
                                }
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
