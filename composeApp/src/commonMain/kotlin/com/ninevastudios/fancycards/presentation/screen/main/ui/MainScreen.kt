package com.ninevastudios.fancycards.presentation.screen.main.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    paddingValues: PaddingValues
) {
    val viewModel = koinViewModel<MainViewModel>()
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
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    println("MY_LOG_2 --- FavoriteCardsList")
    Button(onClick = {}) {
        Text("Helloo")
    }
    LazyColumn() {
        items(
            items = uiState.cards,
            key = { it.card.cardId }) { item ->
//            val pagerState = rememberPagerState(pageCount = { uiState.cards.size })
//            val currentPage = pagerState.settledPage

           // println("MY_LOG_2 --- LazyColumn")
        }
    }

//    if (userCards.isNotEmpty()) {
//        val currentCard = userCards[pagerState.currentPage]
//        val accentColorString = currentCard.brand.accentColor.removePrefix("#")
//        val test = "#03DAC5".removePrefix("#").toLong(16)
//        val accentColorLong = accentColorString.toLong(16)
//        println("MY_LOG_2 --- test $test")
//        val targetColor = Color(test)
//        println("MY_LOG_2 --- targetColor $targetColor")
//
//        val currentTitle = "${currentCard.brand.name} - [${currentCard.card.number}]"
//        val titleStyle = MaterialTheme.typography.bodyLarge.copy(
//            color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center, fontSize = 24.sp
//        )
//        val animatedColor by animateColorAsState(
//            targetValue = targetColor,
//            animationSpec = tween(durationMillis = 600),
//            label = "accentColorAnimation"
//        )
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(
//                    brush = Brush.radialGradient(
//                        colors = listOf(
////                            Color.White,
//                            targetColor,
////                            Color(424242),
////                            Color(212121),
//                            animatedColor
//                        ),
//                        center = Offset.Zero,
//                        radius = 2400f
//                    )
//                )
//                .padding(paddingValues)
//                .verticalScroll(rememberScrollState())
//        ) {
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .fillMaxHeight(0.75f)
//            ) {
//                Column(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(32.dp)
//                ) {
//                    AnimatedContent(
//                        targetState = currentPage,
//                        transitionSpec = {
//                            slideInHorizontally(tween(500)) togetherWith fadeOut()
//                        }
//                    ) {
//                        Text(
//                            text = currentTitle,
//                            style = titleStyle,
//                            textAlign = TextAlign.Start
//                        )
//                    }
//                }
////                HorizontalPager() {
////
////                }
//            }
//        }
//
////        FancyCard(uiState, currentPage)
//    }
}

private fun Color.darken(darkenBy: Float = 0.3f, alpha: Float = 0.3f) = copy(
    red = red * darkenBy,
    green = green * darkenBy,
    blue = blue * darkenBy,
    alpha = alpha * alpha
)
