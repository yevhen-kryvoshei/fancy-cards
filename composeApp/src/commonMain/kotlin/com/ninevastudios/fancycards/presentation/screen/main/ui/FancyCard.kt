package com.ninevastudios.fancycards.presentation.screen.main.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.data.sensor.RotationData
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import qrgenerator.barcodepainter.BarcodeFormat
import qrgenerator.barcodepainter.rememberBarcodePainter
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FancyCard(
    viewModel: MainViewModel,
    selectedCardIndex: Int,
) {
    val uiState = viewModel.uiState.collectAsState().value
    val selectedCard = uiState.cards[selectedCardIndex]
    val isRequireSensorRotation = selectedCard.card.hasRotationBySensor
    val rotationData = if (isRequireSensorRotation) {
        viewModel.rotationDataState.collectAsState().value.rotationData
    } else {
        RotationData()
    }

    var rotationX by remember { mutableFloatStateOf(0f) }
    var rotationY by remember { mutableFloatStateOf(0f) }
    var touchX by remember { mutableFloatStateOf(0.5f) }
    var touchY by remember { mutableStateOf(0.5f) }
    var cardHeight by remember { mutableFloatStateOf(0f) }
    var cardWidth by remember { mutableStateOf(0f) }
    var isFlipped by rememberSaveable { mutableStateOf(false) }

    val cardFlip by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            easing = FastOutSlowInEasing
        )
    )
    val cardAnimationRotationX by animateFloatAsState(
        targetValue = rotationX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    val cardAnimationRotationY by animateFloatAsState(
        targetValue = rotationY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    val cardAnimationTouchX by animateFloatAsState(
        targetValue = touchX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )
    val cardAnimationTouchY by animateFloatAsState(
        targetValue = touchY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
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
    val rotationByGesture = cardAnimationRotationX to (cardAnimationRotationY + cardFlip)
    val rotationBySensor = testX to testY + cardFlip
    val currentRotationAnimationsTargets =
        if (isRequireSensorRotation) rotationBySensor else rotationByGesture

    val gradientByGesture = cardAnimationTouchX to cardAnimationTouchY
    val gradientBySensor = (normalizedRoll / 90f) to (normalizedRoll / 90f)
    val currentGradientAnimationsTargets =
        if (isRequireSensorRotation) gradientBySensor else gradientByGesture
    val localDensity = LocalDensity.current
    Box(
        modifier = Modifier
            .wrapContentSize()
            .onGloballyPositioned { layoutCoordinates ->
                cardWidth = layoutCoordinates.size.width.toFloat()
                cardHeight = layoutCoordinates.size.height.toFloat()
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        rotationX = 0f
                        rotationY = 0f
                        touchX = 0.5f
                        touchY = 0.5f
                    },
                    onDragCancel = {
                        rotationX = 0f
                        rotationY = 0f
                        touchX = 0.5f
                        touchY = 0.5f
                    }
                ) { inputChange, dragOffset ->
                    inputChange.consume()
                    val currentTouchX = inputChange.position.x
                    val currentTouchY = inputChange.position.y
                    val normalizedX = (currentTouchX - cardWidth / 2f) / (cardWidth / 2f)
                    val normalizedY = (currentTouchY - cardHeight / 2f) / (cardHeight / 2f)
                    val maxRotation = 25f
                    rotationX = -normalizedY * maxRotation
                    rotationY = normalizedX * maxRotation
                    touchX = (currentTouchX / cardWidth).coerceIn(0f, 1f)
                    touchY = (currentTouchY / cardHeight).coerceIn(0f, 1f)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        isFlipped = !isFlipped
                    }
                )
            }
            .graphicsLayer {
                this.rotationX = currentRotationAnimationsTargets.first
                this.rotationY = currentRotationAnimationsTargets.second
                cameraDistance = 12f * localDensity.density
            }, contentAlignment = Alignment.Center
    ) {
        CardFace(
            selectedCard = selectedCard,
            flipValue = cardFlip,
            hasGradient = selectedCard.card.hasGradient,
            touchX = currentGradientAnimationsTargets.first,
            touchY = currentGradientAnimationsTargets.second
        )
    }
}

@Composable
fun CardFace(
    modifier: Modifier = Modifier,
    selectedCard: CardWithBrand,
    flipValue: Float,
    hasGradient: Boolean,
    touchX: Float = 0.5f,
    touchY: Float = 0.5f
) {
    val cardLogo = selectedCard.brand.logoUri
    val barcodeText = selectedCard.card.number

    val barcodePainter = rememberBarcodePainter(
        content = barcodeText,
        format = BarcodeFormat.Codabar
    )
    Box(
        modifier = modifier
    ) {
        Card(
            modifier = modifier
                .clip(shape = RoundedCornerShape(20.dp))
                .aspectRatio(1.6f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            if (flipValue <= 90f) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalPlatformContext.current)
                        .data(cardLogo)
                        .build(),
                    placeholder = ColorPainter(Color.White),
                    contentDescription = "",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Column(
                    modifier = Modifier.padding(32.dp)
                        .graphicsLayer(rotationY = 180f)
                ) {
                    Image(
                        alignment = Alignment.Center,
                        painter = barcodePainter,
                        contentDescription = "",
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                    Text(
                        fontSize = 24.sp,
                        text = "CN: $barcodeText",
                    )
                }
            }
        }
        if (hasGradient) {
            val chromaticColors = listOf(
                Color(0xFFFF004c).copy(alpha = 0.12f),
                Color(0xFFFF8200).copy(alpha = 0.12f),
                Color(0xFFFFcb00).copy(alpha = 0.12f),
                Color(0xFFBEFF00).copy(alpha = 0.12f),
                Color(0xFF00FFB1).copy(alpha = 0.12f),
                Color.Transparent
            )
            val partialChromaticColors = listOf(
                Color(0xFF00FFB1).copy(alpha = 0.12f),
                Color.Transparent,
                Color(0xFFFF004c).copy(alpha = 0.12f)
            )
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape = RoundedCornerShape(size = 20.dp))
            ) {
                val staticGradientBrush = Brush.linearGradient(
                    colors = chromaticColors,
                    start = Offset.Zero,
                    end = Offset(
                        x = size.width * 0.5f,
                        y = size.height * 0.5f
                    )
                )
                val angle = (touchX - 0.5f) * 3.14f * 2f
                val motionGradientBrush = Brush.linearGradient(
                    colors = partialChromaticColors,
                    start = Offset(
                        x = size.width * touchX - cos(angle) * size.width * 0.5f,
                        y = size.height * touchY - sin(angle) * size.height * 0.5f,
                    ),
                    end = Offset(
                        x = size.width * touchX + cos(angle) * size.width * 0.5f,
                        y = size.height * touchY + sin(angle) * size.height * 0.5f,
                    )
                )
                //TODO Add another drawRect for staticGradientBrush if needed
                drawRect(
                    brush = motionGradientBrush,
                    size = size,
                    blendMode = BlendMode.Multiply
                )
            }
        }
    }
}
