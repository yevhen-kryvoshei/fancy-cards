package com.ninevastudios.fancycards.presentation.screen.main.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    paddingValues: PaddingValues
) {
    val viewModel = koinViewModel<MainViewModel>()
    ViewmodelLifecycleCallbacks(viewModel)
    Column(
        modifier = Modifier
            .background(Color(0xFF9fa8da))
            .padding(paddingValues)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        FavoriteCardsList(viewModel)
    }
}

@Composable
fun FavoriteCardsList(
    viewModel: MainViewModel,
) {
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.cards.isNotEmpty()) {
        val pageCount = uiState.cards.size
        val pagerState = rememberPagerState(initialPage = uiState.currentFavoriteItem) { pageCount }
        val isCountValid = pagerState.currentPage <= 0 || pagerState.currentPage >= pageCount
        val beyondViewportPageCount = if (isCountValid) pageCount else 0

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
                delay(100)
                pagerState.animateScrollToPage(
                    page = index,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }

//    LazyRow(
//        modifier = Modifier.fillMaxWidth().height(200.dp)
//    ) {
//        items(
//            items = uiState.cards,
//            key = { it.card.cardId }) { currentCard ->
//            val pagerState = rememberPagerState(pageCount = { uiState.cards.size })
//            val currentPage = pagerState.settledPage
//            val pagerCard = items[pagerState.currentPage]
//            val accentColorString = currentCard.brand.accentColor.removePrefix("#")
//            val test = "#03DAC5".removePrefix("#").toLong(16)
//            val accentColorLong = accentColorString.toLong(16)
//            println("MY_LOG_2 --- test $test")
//            val targetColor = Color(test)
//            println("MY_LOG_2 --- targetColor $targetColor")
//
//            val currentTitle = "${currentCard.brand.name} - [${currentCard.card.number}]"
//            val titleStyle = MaterialTheme.typography.bodyLarge.copy(
//                color = Color.White.copy(alpha = 0.7f),
//                textAlign = TextAlign.Center,
//                fontSize = 24.sp
//            )
//            val animatedColor by animateColorAsState(
//                targetValue = targetColor,
//                animationSpec = tween(durationMillis = 600),
//                label = "accentColorAnimation"
//            )
//            Column(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(
//                        brush = Brush.radialGradient(
//                            colors = listOf(
////                            Color.White,
//                                targetColor,
////                            Color(424242),
////                            Color(212121),
//                                animatedColor
//                            ),
//                            center = Offset.Zero,
//                            radius = 2400f
//                        )
//                    )
//                    .padding(paddingValues)
//                    .verticalScroll(rememberScrollState())
//            ) {
//                Column(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .fillMaxHeight(0.75f)
//                ) {
//                    Column(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(32.dp)
//                    ) {
//                        AnimatedContent(
//                            targetState = currentPage,
//                            transitionSpec = {
//                                slideInHorizontally(tween(500)) togetherWith fadeOut()
//                            }
//                        ) {
//                            Text(
//                                text = currentTitle,
//                                style = titleStyle,
//                                textAlign = TextAlign.Start
//                            )
//                        }
//                    }
////                HorizontalPager() {
////
////                }
//                }
//            }
//
//            FancyCard(
//                viewModel = viewModel,
//                selectedCardIndex = currentPage,
//                useGyroscopicAnimations = currentCard.card.hasRotationBySensor,
//                hasGradient = currentCard.card.hasGradient
//            )
//        }
//    }
    } else {
        //TODO show error state for list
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
    Box(modifier = Modifier.height(32.dp)) {
        Row(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pageCount) { iteration ->
                val color =
                    if (currentPageIndex == iteration) Color(0xFF7986CB) else Color(0xFF3F51B5)
                Box(
                    modifier = modifier
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(color)
                        .size(24.dp)
                        .clickable(true) {
                            onClickAction?.invoke(iteration)
                        }
                )
            }
        }
    }
}
