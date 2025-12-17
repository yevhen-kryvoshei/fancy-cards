package com.ninevastudios.fancycards.presentation.screen.details

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.domain.FancyBarcodePainterFactory
import com.ninevastudios.fancycards.domain.getLogoRes
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.card_number_formatted
import fancycards.composeapp.generated.resources.description_barcode
import fancycards.composeapp.generated.resources.description_brand_logo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import qrgenerator.barcodepainter.BarcodeFormat
import qrgenerator.barcodepainter.rememberBarcodePainter

@Composable
fun CardDetailsScreen(
    viewModel: MainViewModel,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color(currentSelectedCard.brand.accentColor)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxSize(0.8f)
                    .aspectRatio(0.66f)
                    .shadow(elevation = 8.dp, shape = cardShape, clip = true),
                colors = CardDefaults.cardColors().copy(containerColor = Color.White),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.3f)
                        .rotate(270f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        alignment = Alignment.Center,
                        painter = barcodePainter,
                        contentDescription = stringResource(Res.string.description_barcode),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 16.dp,
                                bottom = 4.dp
                            )
                    )
                    Text(
                        fontSize = 12.sp,
                        text = stringResource(
                            Res.string.card_number_formatted,
                            barcodeText
                        )
                    )
                }
            }
            val isCustomBrand = currentSelectedCard.brand.isCustom
            val logoDrawable = currentSelectedCard.brand.getLogoRes()
            if (logoDrawable != null) {
                val targetPainter = painterResource(logoDrawable)
                val intrinsicWidth = targetPainter.intrinsicSize.width
                val intrinsicHeight = targetPainter.intrinsicSize.height
                val targetPadding = if (intrinsicWidth.div(intrinsicHeight) <= 2) {
                    20.dp
                } else {
                    8.dp
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .padding(bottom = 48.dp)
                        .aspectRatio(2.5f),
                    shape = cardShape,
                    colors = CardDefaults.cardColors().copy(
                        containerColor = Color(currentSelectedCard.brand.accentColor)
                    )
                ) {
                    if (!isCustomBrand) {
                        Image(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(targetPadding),
                            painter = targetPainter,
                            contentDescription = stringResource(Res.string.description_brand_logo),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentSelectedCard.brand.name,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = Color.DarkGray.copy(
                                        alpha = 0.75f
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
