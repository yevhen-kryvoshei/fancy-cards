package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarDefaults.InputField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun SaveCardAction(
    onAddCardClickedAction: () -> Unit
) {
    TextButton(
        onClick = {
            onAddCardClickedAction.invoke()
        }
    ) {
        Text(
            text = "Save"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCardAction(
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isSearchBarShown by rememberSaveable { mutableStateOf(false) }
    var isExpanded by rememberSaveable { mutableStateOf(false) }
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
                contentDescription = "Card search"
            )
        }
    }

    if (isSearchBarShown) {
        viewModel.onCardSearch(searchQuery)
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
                InputField(
                    modifier = Modifier.focusRequester(focusRequester),
                    query = searchQuery,
                    onQueryChange = {
                        searchQuery = textFieldState.apply {
                            edit {
                                replace(0, length, it)
                            }
                        }.text.toString()
                        scope.launch {
                            viewModel.onCardSearch(it)
                        }
                    },
                    onSearch = {
                        viewModel.onCardSearch(searchQuery)
                    },
                    expanded = isExpanded,
                    onExpandedChange = {
                        isExpanded = false
                    },
                    placeholder = {
                        Text(text = "Search card")
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                viewModel.onCardSearch(searchQuery)
                                isSearchBarShown = false
                                isExpanded = false
                                viewModel.toggleSearchIsActive(false)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search text"
                            )
                        }
                    }
                )
            },
        )
    } else {
        viewModel.onCardSearch("")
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
            contentDescription = "Close screen"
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
            contentDescription = "Close screen"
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
            contentDescription = "Edit card number"
        )
    }

    if (isDialogShown) {
        AlertDialog(
            title = {
                Text(
                    modifier = Modifier
                        .padding(12.dp),
                    text = "Edit card number",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                TextField(
                    value = newCardNumber,
                    onValueChange = {
                        isAllowErrors = true
                        newCardNumber = it
                        isNewNumberValid = newCardNumber.length == 12
                        isNumberNotUsedBefore = newCardNumber != previousCardNumber
                    },
                    supportingText = {
                        if (isAllowErrors) {
                            if (!isNumberNotUsedBefore) {
                                Text(
                                    text = "Card number is the same as before",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        Color.Red.copy(
                                            alpha = 0.7f
                                        )
                                    )
                                )
                            } else if (!isNewNumberValid) {
                                Text(
                                    text = "Card number must be exactly 12 characters long",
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
                        text = "Confirm",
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
                        text = "Cancel",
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
            contentDescription = "Edit card number"
        )
    }
    if (isDialogShown) {
        AlertDialog(
            title = {
                Text(text = "Remove this card?")
            },
            text = {
                Text(text = "This action can't be undone")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCard(currentCard)
                        isDialogShown = false
                    },
                ) {
                    Text(text = "Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        isDialogShown = false
                    }
                ) {
                    Text(text = "Cancel")
                }
            },
            onDismissRequest = {
                isDialogShown = false
            }
        )
    }
}
