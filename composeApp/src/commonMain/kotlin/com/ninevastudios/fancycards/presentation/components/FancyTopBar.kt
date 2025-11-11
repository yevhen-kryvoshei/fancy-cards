@file:OptIn(ExperimentalMaterial3Api::class)

package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

@Composable
fun FancyTopBar(
    viewModel: MainViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val title = uiState.currentScreenTitle ?: "Favorite Cards"
    val subTitle = uiState.currentScreenSubtitle.orEmpty()

    TopAppBar(
        title = {
            Column(
                modifier = Modifier.wrapContentHeight()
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
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color.DarkGray.copy(alpha = 0.9f)
        ),
    )
}
