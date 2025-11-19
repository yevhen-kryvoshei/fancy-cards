package com.ninevastudios.fancycards.presentation.screen.details

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.domain.FancyBarcodePainterFactory
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import qrgenerator.barcodepainter.BarcodeFormat
import qrgenerator.barcodepainter.rememberBarcodePainter

@Composable
fun CardDetailsScreen(
    viewModel: MainViewModel,
    onCardClickedAction: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentSelectedCard = uiState.currentSelectedCard

    if (currentSelectedCard != null) {
        viewModel.setUiStateToCardDetails(currentSelectedCard.brand.name)

        val cardShape = RoundedCornerShape(20.dp)
        val barcodeText = currentSelectedCard.card.number
        val painterFactory = FancyBarcodePainterFactory()
        val barcodePainter = rememberBarcodePainter(
            content = barcodeText,
            format = BarcodeFormat.Codabar,
            factory = painterFactory
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Color(currentSelectedCard.brand.accentColor).copy(alpha = 0.3f)
            ),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxSize(0.8f)
                    .aspectRatio(0.66f)
                    .shadow(elevation = 8.dp, shape = cardShape, clip = true),
                colors = CardDefaults.cardColors().copy(containerColor = Color.White),
            ) {
                Column(
                    modifier = Modifier.clickable(
                        onClick = {
                            onCardClickedAction.invoke()
                        }
                    )
                        .fillMaxSize()
                        .scale(1.2f)
                        .rotate(270f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        alignment = Alignment.TopStart,
                        painter = barcodePainter,
                        contentDescription = "",
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    )
                    Text(
                        fontSize = 24.sp,
                        text = "CN: $barcodeText",
                    )
                }
            }
        }
    }
}
