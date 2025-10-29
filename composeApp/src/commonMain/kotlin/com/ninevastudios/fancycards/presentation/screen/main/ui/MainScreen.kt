package com.ninevastudios.fancycards.presentation.screen.main.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    paddingValues: PaddingValues
) {
    val viewModel = koinViewModel<MainViewModel>()

    var backgroundColor by remember { mutableStateOf(Color(0xFF9fa8da).copy(alpha = 0.4f)) }
    val animatedColor by animateColorAsState(
        targetValue = backgroundColor,
        animationSpec = tween(durationMillis = 1000)
    )
    ViewmodelLifecycleCallbacks(viewModel)
    Column(
        modifier = Modifier
            .background(animatedColor)
            .padding(paddingValues)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        FavoriteCardsList(viewModel) { newColor ->
            backgroundColor = Color(newColor.brand.accentColor).copy(alpha = 0.4f)
        }
    }
}

@Composable
fun FavoriteCardsList(
    viewModel: MainViewModel,
    onCardSelectedAction: (card: CardWithBrand) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.cards.isNotEmpty()) {
        val pageCount = uiState.cards.size
        val pagerState = rememberPagerState(initialPage = uiState.currentFavoriteItem) { pageCount }
        val isCountValid = pagerState.currentPage <= 0 || pagerState.currentPage >= pageCount
        val beyondViewportPageCount = if (isCountValid) pageCount else 0

        LaunchedEffect(pagerState, pageCount) {
            snapshotFlow { pagerState.currentPage }.collect { index ->
                onCardSelectedAction(uiState.cards[pagerState.currentPage])
            }
        }

        PagerAnimatedTitle(
            viewModel = viewModel,
            selectedCardIndex = pagerState.currentPage
        )
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = beyondViewportPageCount
        ) { page ->
            FancyCard(
                viewModel = viewModel,
                selectedCardIndex = page,
            )
        }
        PagerIndicator(pageCount, pagerState.currentPage) { index ->
            coroutineScope.launch {
                pagerState.animateScrollToPage(
                    page = index,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    } else {
        //TODO show error state for list
    }
}

@Composable
fun PagerAnimatedTitle(
    viewModel: MainViewModel,
    selectedCardIndex: Int,
) {
    val uiState = viewModel.uiState.collectAsState().value
    val selectedCard = uiState.cards[selectedCardIndex]
    val title = selectedCard.brand.name.uppercase()
    val subTitle = "CN: [ ${selectedCard.card.number} ]"

    Row(
        modifier = Modifier.fillMaxWidth(0.87f).wrapContentHeight()
            .background(
                Color.LightGray.copy(alpha = 0.7f),
                RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            AnimatedContent(
                targetState = selectedCard,
                transitionSpec = {
                    slideInHorizontally(tween(500)) togetherWith fadeOut()
                }, label = "Title animation"
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    letterSpacing = TextUnit(1.2f, TextUnitType.Sp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedContent(
                targetState = selectedCard,
                transitionSpec = {
                    fadeIn(tween(700, 250)) togetherWith fadeOut()
                }
            ) {
                Text(
                    text = subTitle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun Color.darken(darkenBy: Float = 0.3f, alpha: Float = 0.3f) = copy(
    red = red * darkenBy,
    green = green * darkenBy,
    blue = blue * darkenBy,
    alpha = alpha * alpha
)

@Composable
private fun ViewmodelLifecycleCallbacks(viewModel: MainViewModel) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val lifecycleObserver = remember {
        object : DefaultLifecycleObserver {
            override fun onPause(owner: LifecycleOwner) {
                super.onPause(owner)
                viewModel.onPause()
            }

            override fun onResume(owner: LifecycleOwner) {
                super.onResume(owner)
                viewModel.onResume()
            }
        }
    }
    DisposableEffect(lifecycle) {
        lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycle.removeObserver(lifecycleObserver)
        }
    }
}

@Composable
fun PagerIndicator(
    pageCount: Int,
    currentPageIndex: Int,
    modifier: Modifier = Modifier,
    onClickAction: ((index: Int) -> Unit)? = null
) {
    Box(modifier = Modifier.height(24.dp)) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pageCount) { iteration ->
                val color =
                    if (currentPageIndex == iteration) Color.LightGray.copy(alpha = 0.7f) else Color.DarkGray.copy(alpha = 0.7f)
                Box(
                    modifier = modifier
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(color)
                        .size(16.dp)
                        .clickable(true) {
                            onClickAction?.invoke(iteration)
                        }
                )
            }
        }
    }
}
