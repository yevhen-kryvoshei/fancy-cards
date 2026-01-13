package com.ninevastudios.fancycards.presentation.screen.addcard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.components.CommonButton
import com.ninevastudios.fancycards.presentation.theme.colorList
import com.ninevastudios.fancycards.presentation.theme.commonCardShape
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_scan_card_number
import fancycards.composeapp.generated.resources.description_item_selected
import fancycards.composeapp.generated.resources.err_card_name_empty
import fancycards.composeapp.generated.resources.err_card_name_long
import fancycards.composeapp.generated.resources.err_card_number_length
import fancycards.composeapp.generated.resources.label_add_card_hint
import fancycards.composeapp.generated.resources.label_enter_card_name
import fancycards.composeapp.generated.resources.label_enter_card_number
import org.jetbrains.compose.resources.stringResource

@Composable
fun CardConfirmationScreen(
    paddingValues: PaddingValues,
    mainViewModel: MainViewModel,
    addCardViewModel: AddCardViewModel,
) {
    mainViewModel.setUiStateToCardConfirmation()

    val addCardState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    val onStyleSelectedAction: (Int?) -> Unit = {
        addCardViewModel.setCurrentCardColor(it)
        addCardViewModel.setCurrentCardBrand(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        HintView()
        CardNameInput(addCardViewModel)
        CardNumberInput(addCardViewModel)
        if (addCardState.isCustomBrand) {
            CustomStyleList(onStyleSelectedAction)
        }
        ScanCardNumberButton {
            mainViewModel.goBack()
        }
    }

}

@Composable
private fun HintView() {
    Text(
        modifier = Modifier
            .padding(4.dp),
        text = stringResource(Res.string.label_add_card_hint),
        style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        textAlign = TextAlign.Start
    )
}

@Composable
private fun CardNameInput(
    addCardViewModel: AddCardViewModel,
) {
    var isCardNameTooLong by remember { mutableStateOf(false) }
    var isCardNameEmpty by remember { mutableStateOf(false) }
    var isAllowErrors by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }

    TextField(
        maxLines = 1,
        modifier = Modifier
            .fillMaxWidth(0.7f)
            .padding(4.dp),
        value = inputValue,
        onValueChange = {
            isAllowErrors = true
            inputValue = it
            isCardNameTooLong = inputValue.length >= 24
            isCardNameEmpty = inputValue.isEmpty()

            if (!isCardNameTooLong && !isCardNameEmpty) {
                addCardViewModel.setCurrentCardName(inputValue)
            } else {
                addCardViewModel.setCurrentCardName(null)
            }
        },
        singleLine = true,
        placeholder = {
            Text(text = stringResource(Res.string.label_enter_card_name))
        },
        supportingText = {
            if (isAllowErrors) {
                if (isCardNameTooLong) {
                    Text(
                        text = stringResource(Res.string.err_card_name_long),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                } else if (isCardNameEmpty) {
                    Text(
                        text = stringResource(Res.string.err_card_name_empty),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
    )
}

@Composable
private fun CardNumberInput(
    addCardViewModel: AddCardViewModel,
) {
    var isNewNumberValid by remember { mutableStateOf(false) }
    var isAllowErrors by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }
    TextField(
        maxLines = 1,
        modifier = Modifier.fillMaxWidth(0.7f)
            .padding(4.dp),
        value = inputValue,
        onValueChange = {
            isAllowErrors = true
            inputValue = it
            isNewNumberValid = inputValue.length in 4..20

            if (isNewNumberValid) {
                addCardViewModel.setCurrentCardNumber(inputValue)
            } else {
                addCardViewModel.setCurrentCardNumber(null)
            }
        },
        placeholder = {
            Text(text = stringResource(Res.string.label_enter_card_number))
        },
        supportingText = {
            if (isAllowErrors) {
                if (!isNewNumberValid) {
                    Text(
                        text = stringResource(Res.string.err_card_number_length),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
    )
}

@Composable
private fun CustomStyleList(
    onStyleSelectedAction: (Int?) -> Unit
) {
    var selectedColor by remember { mutableStateOf<Int?>(null) }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 80.dp),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = colorList, key = { it }) { currentColor ->
            val aRGBColor = Color(currentColor).toArgb()
            val isSelected = aRGBColor == selectedColor
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .wrapContentSize(align = Alignment.Center)
                    .clip(commonCardShape)
                    .background(
                        shape = commonCardShape,
                        color = if (isSelected) Color.LightGray else Color.Transparent
                    )
                    .border(
                        width = 2.dp, shape = commonCardShape, color =
                            if (isSelected) Color.LightGray else Color.Transparent
                    ).clickable {
                        selectedColor = if (isSelected) null else aRGBColor
                        onStyleSelectedAction(selectedColor)
                    },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .aspectRatio(1f),
                    shape = commonCardShape,
                    colors = CardDefaults.cardColors().copy(
                        containerColor = Color(currentColor)
                    )
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                imageVector = Icons.Default.CheckCircle,
                                tint = Color.White,
                                contentDescription = stringResource(Res.string.description_item_selected)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanCardNumberButton(
    onScanButtonClickedAction: () -> Unit
) {
    CommonButton(
        text = stringResource(Res.string.btn_scan_card_number)
    ) {
        onScanButtonClickedAction.invoke()
    }
}
