package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ninevastudios.fancycards.presentation.theme.commonCardShape
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_enter_number_manually
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OverlayView(
    addCardViewModel: AddCardViewModel,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier.fillMaxHeight().padding(paddingValues)
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .weight(0.75f)
                .border(
                    width = 2.dp,
                    color = Color.White,
                    shape = commonCardShape
                ).aspectRatio(1.6f),
            colors = CardDefaults.cardColors().copy(
                containerColor = Color.Transparent
            )
        ) {}
        Column(
            modifier = Modifier.weight(0.25f),
            verticalArrangement = Arrangement.Bottom
        ) {
            CommonButton(
                text = stringResource(Res.string.btn_enter_number_manually),
            ) { addCardViewModel.setNeedToScanCard(false) }
        }
    }
}
