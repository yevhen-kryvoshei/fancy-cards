package com.ninevastudios.fancycards.presentation.screen.carousel.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

@Composable
internal fun PagerAnimatedTitle(
    viewModel: MainViewModel,
    selectedCardIndex: Int,
) {
    val uiState = viewModel.uiState.collectAsState().value
    val selectedCard = uiState.favoriteCards[selectedCardIndex]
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
