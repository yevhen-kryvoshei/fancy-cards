package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.theme.smallCardShape
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.description_brand_search
import fancycards.composeapp.generated.resources.description_card_search
import fancycards.composeapp.generated.resources.description_clear_search_text
import fancycards.composeapp.generated.resources.description_close_action
import fancycards.composeapp.generated.resources.description_delete_card
import fancycards.composeapp.generated.resources.description_edit_card
import fancycards.composeapp.generated.resources.description_go_back_action
import fancycards.composeapp.generated.resources.err_card_name_same
import fancycards.composeapp.generated.resources.err_card_number_length
import fancycards.composeapp.generated.resources.label_brand_search
import fancycards.composeapp.generated.resources.label_cancel
import fancycards.composeapp.generated.resources.label_card_search
import fancycards.composeapp.generated.resources.label_confirm
import fancycards.composeapp.generated.resources.label_delete
import fancycards.composeapp.generated.resources.label_edit_card
import fancycards.composeapp.generated.resources.label_remove_card
import fancycards.composeapp.generated.resources.label_remove_warning
import fancycards.composeapp.generated.resources.label_save
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun SaveCardAction(
    addCardViewModel: AddCardViewModel,
    onAddCardClickedAction: () -> Unit
) {
    val addCardState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    val inputsAreValid = !addCardState.currentCardName.isNullOrEmpty()
        && !addCardState.currentCardName.isNullOrBlank()
        && !addCardState.currentCardNumber.isNullOrEmpty()
        && !addCardState.currentCardNumber.isNullOrBlank()
    val imagesAreAvailable = addCardState.currentCardBrand != null
        || addCardState.currentCardColor != null

    var isSaveEnabled by remember { mutableStateOf(false) }
    isSaveEnabled = inputsAreValid && imagesAreAvailable

    TextButton(
        enabled = isSaveEnabled,
        onClick = {
            onAddCardClickedAction.invoke()
        }
    ) {
        Text(
            text = stringResource(Res.string.label_save),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCardAction(
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchTextRes = when (uiState.currentDestination) {
        Destination.Screen.Tiles -> stringResource(Res.string.label_card_search) to
            stringResource(Res.string.description_card_search)
        Destination.Screen.BrandSelection -> stringResource(Res.string.label_brand_search) to
            stringResource(Res.string.description_brand_search)
        else -> null
    }
    var isSearchBarShown by rememberSaveable { mutableStateOf(false) }
    val state = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()
    var searchQuery by remember { mutableStateOf(uiState.lastSearchedQuery.orEmpty()) }
    val focusRequester = remember { FocusRequester() }

    if (!uiState.isSearchActive) {
        IconButton(
            onClick = {
                isSearchBarShown = !isSearchBarShown
                viewModel.toggleSearchIsActive(isSearchBarShown)
            }
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = searchTextRes?.second
            )
        }
    }

    if (isSearchBarShown) {
        viewModel.onSearch(searchQuery)
        val scope = rememberCoroutineScope()
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp).padding(16.dp)
                .semantics {
                    isTraversalGroup = true
                },
            state = state,
            inputField = {
                TextField(
                    modifier = Modifier.focusRequester(focusRequester),
                    colors = TextFieldDefaults.colors().copy(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    shape = smallCardShape,
                    singleLine = true,
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = textFieldState.apply {
                            edit {
                                replace(0, length, it)
                            }
                        }.text.toString()
                        scope.launch {
                            viewModel.onSearch(it)
                        }
                    },
                    placeholder = {
                        Text(
                            text = searchTextRes?.first.orEmpty()
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                viewModel.onSearch(searchQuery)
                                viewModel.toggleSearchIsActive(false)
                                isSearchBarShown = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(
                                    Res.string.description_clear_search_text
                                )
                            )
                        }
                    }
                )
            },
        )
    } else {
        viewModel.onSearch("")
    }
}

@Composable
fun BackAction(
    onBackClickedAction: () -> Unit
) {
    IconButton(
        modifier = Modifier
            .padding(horizontal = 2.dp),
        onClick = {
            onBackClickedAction.invoke()
        }
    ) {
        Icon(
            imageVector = Icons.Filled.ArrowBackIosNew,
            contentDescription = stringResource(Res.string.description_go_back_action)
        )
    }
}

@Composable
fun CloseAction(
    onCloseClickedAction: () -> Unit
) {
    IconButton(
        modifier = Modifier
            .padding(horizontal = 2.dp),
        onClick = {
            onCloseClickedAction()
        }
    ) {
        Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = stringResource(Res.string.description_close_action)
        )
    }
}

@Composable
fun EditCardAction(
    currentCard: CardWithBrand,
    viewModel: MainViewModel
) {
    val previousCardNumber = currentCard.card.number
    //TODO decide on card number type and check for it, currently should be codabar type
    var isDialogShown by remember { mutableStateOf(false) }
    var newCardNumber by remember { mutableStateOf(currentCard.card.number) }
    var isNewNumberValid by remember { mutableStateOf(false) }
    var isNumberNotUsedBefore by remember { mutableStateOf(false) }
    var isAllowErrors by remember { mutableStateOf(false) }

    IconButton(
        onClick = {
            isDialogShown = !isDialogShown
        }
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(Res.string.description_edit_card)
        )
    }

    if (isDialogShown) {
        AlertDialog(
            title = {
                Text(
                    modifier = Modifier
                        .padding(12.dp),
                    text = stringResource(Res.string.label_edit_card),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                TextField(
                    value = newCardNumber,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    onValueChange = {
                        isAllowErrors = true
                        newCardNumber = it
                        isNewNumberValid = newCardNumber.isNotEmpty()
                        isNumberNotUsedBefore = newCardNumber != previousCardNumber
                    },
                    supportingText = {
                        if (isAllowErrors) {
                            if (!isNumberNotUsedBefore) {
                                Text(
                                    text = stringResource(Res.string.err_card_name_same),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        Color.Red.copy(
                                            alpha = 0.7f
                                        )
                                    )
                                )
                            } else if (!isNewNumberValid) {
                                Text(
                                    text = stringResource(Res.string.err_card_number_length),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        Color.Red.copy(
                                            alpha = 0.7f
                                        )
                                    )
                                )
                            }
                        }
                    }
                )
            },
            onDismissRequest = {},
            modifier = Modifier,
            confirmButton = {
                TextButton(
                    enabled = isNewNumberValid && isNumberNotUsedBefore,
                    onClick = {
                        viewModel.updateCard(
                            currentCard.copy(
                                card = currentCard.card.copy(
                                    number = newCardNumber
                                )
                            )
                        )
                        isDialogShown = false
                    }
                ) {
                    Text(
                        text = stringResource(Res.string.label_confirm),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        isDialogShown = false
                    }
                ) {
                    Text(
                        text = stringResource(Res.string.label_cancel),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        )
    }
}

@Composable
fun DeleteCardAction(
    currentCard: CardWithBrand,
    viewModel: MainViewModel
) {
    var isDialogShown by remember { mutableStateOf(false) }
    IconButton(
        onClick = {
            isDialogShown = !isDialogShown
        }
    ) {
        Icon(
            imageVector = Icons.Outlined.DeleteForever,
            contentDescription = stringResource(Res.string.description_delete_card)
        )
    }
    if (isDialogShown) {
        AlertDialog(
            title = {
                Text(text = stringResource(Res.string.label_remove_card))
            },
            text = {
                Text(text = stringResource(Res.string.label_remove_warning))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCard(currentCard)
                        isDialogShown = false
                    },
                ) {
                    Text(text = stringResource(Res.string.label_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        isDialogShown = false
                    }
                ) {
                    Text(text = stringResource(Res.string.label_cancel))
                }
            },
            onDismissRequest = {
                isDialogShown = false
            }
        )
    }
}
