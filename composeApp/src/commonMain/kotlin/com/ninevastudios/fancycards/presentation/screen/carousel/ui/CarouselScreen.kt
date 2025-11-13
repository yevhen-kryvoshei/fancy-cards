package com.ninevastudios.fancycards.presentation.screen.carousel.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.presentation.screen.carousel.components.FancyCardsList
import com.ninevastudios.fancycards.presentation.screen.carousel.components.ViewmodelLifecycleCallbacks
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CarouselScreen(
    paddingValues: PaddingValues,
    onCardSelectedAction: (CardWithBrand) -> Unit,
    onBrightnessChangeRequired: (Boolean) -> Unit,
) {
    val viewModel = koinViewModel<MainViewModel>()
    var backgroundColor by remember { mutableStateOf(Color.White.copy(alpha = 0.4f)) }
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
        FancyCardsList(
            viewModel = viewModel,
            onCardSelectedAction = { selectedCard ->
                backgroundColor = Color(selectedCard.brand.accentColor).copy(alpha = 0.4f)
                onCardSelectedAction.invoke(selectedCard)
            },
            onBrightnessChangeRequired = onBrightnessChangeRequired
        )
    }
}
