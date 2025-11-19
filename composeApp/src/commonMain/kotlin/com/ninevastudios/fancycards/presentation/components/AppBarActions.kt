package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddCard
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AddCardAction(
    viewModel: MainViewModel
) {
    IconButton(
        onClick = {
            viewModel.goToSettingsScreen()
        }
    ) {
        Icon(
            imageVector = Icons.Outlined.AddCard,
            contentDescription = "Edit card number"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCardAction(
    viewModel: MainViewModel
) {
    var isSearchBarShown by rememberSaveable { mutableStateOf(false) }
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val state = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()
    var searchQuery by remember { mutableStateOf("") }

    IconButton(
        onClick = {
            isSearchBarShown = !isSearchBarShown
        }
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Card search"
        )
    }

    if (isSearchBarShown) {
        val scope = rememberCoroutineScope()
        SearchBar(
            modifier = Modifier.semantics {
                isTraversalGroup = true
            },
            state = state,
            inputField = {
                SearchBarDefaults.InputField(
                    query = searchQuery,
                    onQueryChange = {
                        searchQuery = textFieldState.apply {
                            edit {
                                replace(0, length, it)
                            }
                        }.text.toString()
                        scope.launch {
                            delay(1000)
                            viewModel.onCardSearch(it)
                        }
                    },
                    onSearch = {
                        viewModel.onCardSearch(searchQuery)
                    },
                    expanded = isExpanded,
                    onExpandedChange = {
                        isExpanded = it
                    },
                    placeholder = {
                        Text(text = "Search card")
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                isSearchBarShown = false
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
    }
}

@Composable
fun CloseDetailsAction(
    onCloseClickedAction: () -> Unit
) {
    IconButton(
        modifier = Modifier
            .padding(horizontal = 2.dp),
        onClick = {
            onCloseClickedAction.invoke()
        }
    ) {
        Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Close card details screen"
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
//        Dialog(
//            onDismissRequest = {}
//        ) {
//            Card(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .wrapContentHeight()
//            ) {
//                Column(
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    horizontalAlignment = Alignment.CenterHorizontally
//                ) {
//                    Text(
//                        modifier = Modifier
//                            .padding(12.dp),
//                        text = "Edit card number",
//                        textAlign = TextAlign.Center,
//                        style = MaterialTheme.typography.titleLarge,
//                    )
//                    TextField(
//                        modifier = Modifier
//                            .padding(12.dp),
//                        value = newCardNumber,
//                        onValueChange = {
//                            isAllowErrors = true
//                            newCardNumber = it
//                            isNewNumberValid = newCardNumber.length == 12
//                            isNumberNotUsedBefore = newCardNumber != previousCardNumber
//                        },
//                        supportingText = {
//                            if (isAllowErrors) {
//                                if (!isNumberNotUsedBefore) {
//                                    Text(
//                                        text = "Card number is the same as before",
//                                        style = MaterialTheme.typography.bodySmall.copy(
//                                            Color.Red.copy(
//                                                alpha = 0.7f
//                                            )
//                                        )
//                                    )
//                                } else if (!isNewNumberValid) {
//                                    Text(
//                                        text = "Card number must be exactly 12 characters long",
//                                        style = MaterialTheme.typography.bodySmall.copy(
//                                            Color.Red.copy(
//                                                alpha = 0.7f
//                                            )
//                                        )
//                                    )
//                                }
//                            }
//                        }
//                    )
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(4.dp),
//                        horizontalArrangement = Arrangement.SpaceEvenly
//                    ) {
//                        TextButton(
//                            enabled = isNewNumberValid && isNumberNotUsedBefore,
//                            onClick = {
//                                viewModel.updateCard(
//                                    currentCard.copy(
//                                        card = currentCard.card.copy(
//                                            number = newCardNumber
//                                        )
//                                    )
//                                )
//                                isDialogShown = false
//                            }
//                        ) {
//                            Text(
//                                text = "Confirm",
//                                textAlign = TextAlign.Center,
//                                style = MaterialTheme.typography.bodyMedium
//                            )
//                        }
//                        TextButton(
//                            onClick = {
//                                isDialogShown = false
//                            }
//                        ) {
//                            Text(
//                                text = "Cancel",
//                                textAlign = TextAlign.Center,
//                                style = MaterialTheme.typography.bodyMedium
//                            )
//                        }
//                    }
//                }
//            }
//        }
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
