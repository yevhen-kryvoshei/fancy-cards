package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_enter_number_manually
import fancycards.composeapp.generated.resources.btn_import_from_image
import org.jetbrains.compose.resources.stringResource


@Composable
internal fun OverlayView(
    innerPaddings: PaddingValues,
    addCardViewModel: AddCardViewModel
) {
    val cardShape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier.fillMaxHeight()
    ) {
        Column(
            modifier = Modifier.weight(0.8f),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .padding(24.dp)
                    .border(
                        width = 2.dp,
                        color = Color.White,
                        shape = cardShape
                    ).aspectRatio(1.6f),
                colors = CardDefaults.cardColors().copy(
                    containerColor = Color.Transparent
                )
            ) {}
        }
        Column(
            modifier = Modifier.weight(0.2f),
            verticalArrangement = Arrangement.Center
        ) {
//            TextButton(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(60.dp)
//                    .padding(8.dp)
//                    .background(color = Color.White, RoundedCornerShape(12.dp)),
//                onClick = {
//
//                },
//            ) {
//                Text(
//                    text = stringResource(Res.string.btn_import_from_image),
//                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
//                )
//            }
            TextButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(8.dp)
                    .background(color = Color.White, RoundedCornerShape(12.dp)),
                onClick = {
                    addCardViewModel.setNeedToScanCard(false)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.btn_enter_number_manually),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
                )
            }
        }
    }

//    Column(
//        modifier = Modifier.fillMaxSize().padding(paddingValues = innerPaddings),
//    ) {
//        Column(
//            Modifier.fillMaxHeight(0.7f),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            Card(
//                modifier = Modifier
//                    .padding(24.dp)
//                    .border(width = 2.dp, color = Color.White, shape = cardShape)
//                    .aspectRatio(1.6f),
//                colors = CardDefaults.cardColors().copy(containerColor = Color.Transparent)
//            ) {
//            }
//        }
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .fillMaxHeight(0.3f)
//                .padding(bottom = 16.dp)
//                .background(color = Color.Transparent),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Bottom
//        ) {
//            TextButton(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(60.dp)
//                    .padding(8.dp)
//                    .background(color = Color.White, RoundedCornerShape(12.dp)),
//                onClick = {
//
//                },
//            ) {
//                Text(
//                    text = stringResource(Res.string.btn_import_from_image),
//                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
//                )
//            }
//            TextButton(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(60.dp)
//                    .padding(8.dp)
//                    .background(color = Color.White, RoundedCornerShape(12.dp)),
//                onClick = {
//                    addCardViewModel.setNeedToScanCard(false)
//                },
//                shape = RoundedCornerShape(8.dp)
//            ) {
//                Text(
//                    text = stringResource(Res.string.btn_enter_number_manually),
//                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
//                )
//            }
//        }
//    }
}
