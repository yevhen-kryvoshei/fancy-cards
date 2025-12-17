package com.ninevastudios.fancycards.presentation.screen.carousel.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeGesturesPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.CardWithBrand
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun FancyCard(
    viewModel: MainViewModel,
    selectedCardIndex: Int,
) {
    RotationReactedCard(
        viewModel = viewModel,
        selectedCardIndex = selectedCardIndex
    )
}

@Composable
internal fun RotationReactedCard(
    viewModel: MainViewModel,
    selectedCardIndex: Int,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val rotationState by viewModel.rotationDataState.collectAsStateWithLifecycle()
    val selectedCard = uiState.favoriteCards[selectedCardIndex]
    val rotationData = rotationState.rotationData
    var isFlipped by rememberSaveable { mutableStateOf(false) }

    val cardFlip by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        )
    )
    val moreCardFlip by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 360f,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        )
    )
    val normalizedPitch = ((rotationData.pitch / 180) * 30f).toFloat()
    val normalizedRoll = ((rotationData.roll / 90f) * 20).toFloat()
    val testX by animateFloatAsState(
        targetValue = normalizedPitch,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    val testY by animateFloatAsState(
        targetValue = normalizedRoll,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    val targetFlip = if (isFlipped) moreCardFlip else cardFlip
    val rotationBySensor = testX to testY + targetFlip
    val gradientBySensor = (normalizedRoll / 90f) to (normalizedRoll / 90f)
    val localDensity = LocalDensity.current

    val cardScaleMod = animateFloatAsState(
        targetValue = if ((targetFlip >= 90f && targetFlip < 180f)
            || (targetFlip >= 270f && targetFlip < 360f)
        ) 0.75f else 1f,
        animationSpec = tween(
            durationMillis = 250,
            easing = LinearEasing
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeGesturesPadding()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        isFlipped = !isFlipped
                        viewModel.toggleFullBrightness(isFlipped)
                    }
                )
            }
            .graphicsLayer {
                scaleX = cardScaleMod.value
                scaleY = cardScaleMod.value
                this.rotationX = rotationBySensor.first
                this.rotationY = rotationBySensor.second
                cameraDistance = 12f * localDensity.density
            },
        contentAlignment = Alignment.Center
    ) {
        CardFace(
            selectedCard = selectedCard,
            flipValue = targetFlip,
            touchX = gradientBySensor.first,
            touchY = gradientBySensor.second
        )
    }
}

@Composable
private fun CardFace(
    modifier: Modifier = Modifier,
    selectedCard: CardWithBrand,
    flipValue: Float,
    touchX: Float = 0.5f,
    touchY: Float = 0.5f
) {
    val cardShape = RoundedCornerShape(20.dp)
    val barcodeShape = RoundedCornerShape(8.dp)
    val barcodeText = selectedCard.card.number
    val painterFactory = FancyBarcodePainterFactory()
    val barcodePainter = rememberBarcodePainter(
        content = barcodeText,
        format = BarcodeFormat.Codabar,
        factory = painterFactory
    )
    val shouldDisplayFrontSide = (flipValue in 270f..360f) || (flipValue in 0f..90f)
    val isCustomBrand = selectedCard.brand.isCustom
    val logoDrawable = selectedCard.brand.getLogoRes()
    val targetBackground = if (logoDrawable != null && shouldDisplayFrontSide) {
        Color(selectedCard.brand.accentColor)
    } else {
        Color.White
    }
    Box(
        modifier = modifier
            .shadow(24.dp, cardShape)
    ) {
        Card(
            modifier = modifier
                .clip(shape = cardShape)
                .aspectRatio(0.66f),
            colors = CardDefaults.cardColors(containerColor = targetBackground),
        ) {
            if (shouldDisplayFrontSide) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    var targetPadding = 8.dp
                    var targetPainter: Painter = rememberVectorPainter(Icons.Filled.Image)

                    if (logoDrawable != null) {
                        targetPainter = painterResource(logoDrawable)
                        val intrinsicWidth = targetPainter.intrinsicSize.width
                        val intrinsicHeight = targetPainter.intrinsicSize.height
                        if (intrinsicWidth.div(intrinsicHeight) <= 2) {
                            targetPadding = 20.dp
                        }
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxSize(0.65f)
                            .aspectRatio(1f),
                        shape = cardShape,
                        colors = CardDefaults.cardColors().copy(containerColor = targetBackground)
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
                                    text = selectedCard.brand.name,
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
                    Card(
                        modifier = modifier
                            .wrapContentSize()
                            .padding(bottom = 24.dp)
                            .padding(horizontal = 24.dp)
                            .clip(shape = barcodeShape)
                            .aspectRatio(1.6f),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().clip(barcodeShape),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                alignment = Alignment.Center,
                                painter = barcodePainter,
                                contentDescription = stringResource(Res.string.description_barcode),
                                modifier = Modifier.fillMaxWidth(0.85f)
                                    .wrapContentHeight(align = Alignment.Top).padding(top = 8.dp)
                            )
                            Text(
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                text = barcodeText,
                                letterSpacing = 1.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .aspectRatio(0.66f)
                        .graphicsLayer(rotationY = 180f, scaleX = 1.3f, scaleY = 1.3f)
                        .rotate(270f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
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
        }
        val reflectionColor = listOf(
            Color(0xEEEEEE).copy(alpha = 0.12f),
            Color(0xBDBDBD).copy(alpha = 0.12f),
            Color.Transparent,
            Color(0xBDBDBD).copy(alpha = 0.12f),
            Color(0xEEEEEE).copy(alpha = 0.12f),
        )
        if (selectedCard.card.hasGradient) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape = cardShape)
            ) {
                val staticGradientBrush = Brush.linearGradient(
                    colors = reflectionColor,
                    start = Offset.Zero,
                    end = Offset(
                        x = size.width * 0.5f,
                        y = size.height * 0.5f
                    )
                )
                val angle = (touchX - 0.5f) * 3.14f * 2f
                val motionGradientBrush = Brush.linearGradient(
                    colors = reflectionColor,
                    start = Offset(
                        x = size.width * touchX - cos(angle) * size.width * 0.5f,
                        y = size.height * touchY - sin(angle) * size.height * 0.5f,
                    ),
                    end = Offset(
                        x = size.width * touchX + cos(angle) * size.width * 0.5f,
                        y = size.height * touchY + sin(angle) * size.height * 0.5f,
                    )
                )
                drawRect(
                    brush = staticGradientBrush,
                    size = size,
                    blendMode = BlendMode.Multiply
                )
                drawRect(
                    brush = motionGradientBrush,
                    size = size,
                    blendMode = BlendMode.Multiply
                )
            }
        }
    }
}
