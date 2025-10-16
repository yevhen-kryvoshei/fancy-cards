@file:OptIn(ExperimentalMaterial3Api::class)

package com.ninevastudios.fancycards.presentation.screen.main.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    paddingValues: PaddingValues
) {
    val viewModel = koinViewModel<MainViewModel>()
    Column(
        modifier = Modifier
            .background(Color.DarkGray)
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        FavoriteCardsList(viewModel, paddingValues)
    }
}

@Composable
fun FavoriteCardsList(
    viewModel: MainViewModel,
    paddingValues: PaddingValues
) {
    viewModel.getDefaultUserCards()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userCards = viewModel.uiState.collectAsStateWithLifecycle().value.cards

//    val pagerState by rememberPagerState()
//    HorizontalPager()
    FancyCard()
}

@Composable
fun FancyCard(

) {
    var rotationX by remember { mutableFloatStateOf(0f) }
    var rotationY by remember { mutableFloatStateOf(0f)}
    var touchX by remember { mutableFloatStateOf(0.5f) }
    var touchY by remember { mutableStateOf(0.5f) }
    var cardHeight by remember { mutableFloatStateOf(0f) }
    var cardWidth by remember { mutableStateOf(0f) }

    var isFlipped by rememberSaveable { mutableStateOf(false) }
    val cardAnimationFlip by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing) //TODO try Linear and compare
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
    val cardAnimationY by animateFloatAsState(
        targetValue = touchY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )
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
                this.rotationY = cardAnimationFlip + cardAnimationRotationY
                this.rotationX = cardAnimationRotationX
                cameraDistance = 12f * localDensity.density
            }, contentAlignment = Alignment.Center
    ) {
        CardFace()
    }
}

@Composable
fun CardFace(
    modifier: Modifier = Modifier,
    cardFronImage: Int? = null,
    backgroundColor: Color = Color.White,
    touchX: Float = 0.5f,
    touchY: Float = 0.5f
) {
    Box(
        modifier = modifier
    ) {
        Card(
            modifier = modifier
                .clip(shape = RoundedCornerShape(20.dp))
                .aspectRatio(1.6f),
            colors = CardDefaults.cardColors(containerColor = backgroundColor)
        ) {
        }
    }
}
