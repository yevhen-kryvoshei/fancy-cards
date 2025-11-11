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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeGesturesPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.data.sensor.RotationData
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import qrgenerator.barcodepainter.BarcodeFormat
import qrgenerator.barcodepainter.BarcodePathGenerator
import qrgenerator.barcodepainter.PainterFactory
import qrgenerator.barcodepainter.rememberBarcodePainter
import qrgenerator.qrkitpainter.BufferedPainter
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun FancyCard(
    isVisible: Boolean,
    viewModel: MainViewModel,
    selectedCardIndex: Int,
) {
    val uiState = viewModel.uiState.collectAsState().value
    val selectedCard = uiState.favoriteCards[selectedCardIndex]
    val isRequireSensorRotation = selectedCard.card.hasRotationBySensor
    val rotationData = if (isRequireSensorRotation) {
        viewModel.rotationDataState.collectAsState().value.rotationData
    } else {
        RotationData()
    }

    var rotationX by remember { mutableFloatStateOf(0f) }
    var rotationY by remember { mutableFloatStateOf(0f) }
    var touchX by remember { mutableFloatStateOf(0.5f) }
    var touchY by remember { mutableFloatStateOf(0.5f) }
    var cardHeight by remember { mutableFloatStateOf(0f) }
    var cardWidth by remember { mutableFloatStateOf(0f) }
    var isFlipped by rememberSaveable { mutableStateOf(false) }
    var isRequiredMaxBrightness by rememberSaveable { mutableStateOf(isFlipped)}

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
    val targetFlip = if (isFlipped) moreCardFlip else cardFlip
    val rotationByGesture = cardAnimationRotationX to (cardAnimationRotationY + targetFlip)
    val rotationBySensor = testX to testY + targetFlip
    val currentRotationAnimationsTargets =
        if (isRequireSensorRotation) rotationBySensor else rotationByGesture

    val gradientByGesture = cardAnimationTouchX to cardAnimationTouchY
    val gradientBySensor = (normalizedRoll / 90f) to (normalizedRoll / 90f)
    val currentGradientAnimationsTargets =
        if (isRequireSensorRotation) gradientBySensor else gradientByGesture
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
            .onGloballyPositioned { layoutCoordinates ->
                cardWidth = layoutCoordinates.size.width.toFloat()
                cardHeight = layoutCoordinates.size.height.toFloat()
            }
            .pointerInput(Unit) {
//                detectDragGestures(
//                    onDragEnd = {
//                        rotationX = 0f
//                        rotationY = 0f
//                        touchX = 0.5f
//                        touchY = 0.5f
//                    },
//                    onDragCancel = {
//                        rotationX = 0f
//                        rotationY = 0f
//                        touchX = 0.5f
//                        touchY = 0.5f
//                    }
//                ) { inputChange, dragOffset ->
//                    inputChange.consume()
//                    val currentTouchX = inputChange.position.x
//                    val currentTouchY = inputChange.position.y
//                    val normalizedX = (currentTouchX - cardWidth / 2f) / (cardWidth / 2f)
//                    val normalizedY = (currentTouchY - cardHeight / 2f) / (cardHeight / 2f)
//                    val maxRotation = 25f
//                    rotationX = -normalizedY * maxRotation
//                    rotationY = normalizedX * maxRotation
//                    touchX = (currentTouchX / cardWidth).coerceIn(0f, 1f)
//                    touchY = (currentTouchY / cardHeight).coerceIn(0f, 1f)
//                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (isVisible) {
                            isFlipped = !isFlipped
                        }
                        if (isRequiredMaxBrightness) {
                            viewModel.setBrightnessToMax()
                        } else {
                            viewModel.setBrightnessToNormal()
                        }
                    }
                )
            }
            .graphicsLayer {
                scaleX = cardScaleMod.value
                scaleY = cardScaleMod.value
                this.rotationX = currentRotationAnimationsTargets.first
                this.rotationY = currentRotationAnimationsTargets.second
                cameraDistance = 12f * localDensity.density
            },
        contentAlignment = Alignment.Center
    ) {
        CardFace(
            selectedCard = selectedCard,
            flipValue = targetFlip,
            touchX = currentGradientAnimationsTargets.first,
            touchY = currentGradientAnimationsTargets.second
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
    val cardLogo = selectedCard.brand.largeLogoUrl
    val barcodeText = selectedCard.card.number

    val barcodePainter = rememberBarcodePainter(
        content = barcodeText,
        format = BarcodeFormat.Codabar,
        factory = CustomPainterFactory()
    )
    val cardShape = RoundedCornerShape(20.dp)
    val barcodeShape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier.shadow(24.dp, cardShape)
    ) {
        Card(
            modifier = modifier
                .clip(shape = cardShape)
                .aspectRatio(0.66f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            val shouldDisplayFrontSide = (flipValue in 270f..360f) || (flipValue in 0f..90f)

            if (shouldDisplayFrontSide) {
                Box(
                    contentAlignment = Alignment.BottomCenter
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalPlatformContext.current)
                            .data(cardLogo)
                            .build(),
                        contentDescription = "",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxSize()
                    )
                    Card(
                        modifier = modifier
                            .wrapContentSize()
                            .padding(bottom = 48.dp)
                            .padding(horizontal = 24.dp)
                            .clip(shape = barcodeShape)
                            .aspectRatio(1.6f),
                    ) {
                        Column (
                            modifier = Modifier.fillMaxSize().clip(barcodeShape),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                alignment = Alignment.Center,
                                painter = barcodePainter,
                                contentDescription = "",
                                modifier = Modifier.fillMaxWidth(0.85f).wrapContentHeight(align = Alignment.Top).padding(top = 8.dp)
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
                        .fillMaxSize(fraction = 0.95f)
                        .graphicsLayer(rotationY = 180f, scaleX = 1.2f, scaleY = 1.2f)
                        .rotate(270f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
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

private class CustomPainterFactory: PainterFactory {
    override fun createPainter(
        content: String,
        format: BarcodeFormat,
        brush: Brush,
        pathGenerator: BarcodePathGenerator
    ): Painter {
        return CustomBarcodePainter(format.generator.generate(content), brush, ::defaultBarcodePathGenerator)
    }

    private fun defaultBarcodePathGenerator(dimensions: Size, barcodeData: BooleanArray): Path {
        val path = Path()
        val width = dimensions.width / barcodeData.size
        barcodeData.forEachIndexed { index, bit ->
            if (bit) {
                path.addRect(
                    Rect(
                        left = index * width,
                        top = 0f,
                        right = (index + 1) * width,
                        bottom = dimensions.height
                    )
                )
            }
        }
        return path
    }
}
private class CustomBarcodePainter(
    private val barcodeData : BooleanArray,
    private val brush: Brush = SolidColor(Color.Black),
    private val pathGenerator : BarcodePathGenerator
): BufferedPainter() {
    override fun DrawScope.bufferContent() {
        drawPath(
            path = pathGenerator(size, barcodeData),
            brush = brush
        )
    }

    override val intrinsicSize: Size
        get() = Size(
            width = 6f * barcodeData.size,
            height = 480f
        )
}
