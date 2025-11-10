package com.ninevastudios.fancycards.presentation.screen.carousel.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp

@Composable
internal fun AnimatedTitles(
    title: String,
    subTitle: String,
    key: Any
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(0.87f)
            .wrapContentHeight()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            AnimatedContent(
                targetState = key,
                transitionSpec = {
                    slideInHorizontally(tween(500)) togetherWith fadeOut()
                }, label = "Title animation"
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    letterSpacing = TextUnit(1.2f, TextUnitType.Sp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedContent(
                targetState = key,
                transitionSpec = {
                    fadeIn(tween(700, 250)) togetherWith fadeOut()
                }
            ) {
                Text(
                    text = subTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color.DarkGray.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
