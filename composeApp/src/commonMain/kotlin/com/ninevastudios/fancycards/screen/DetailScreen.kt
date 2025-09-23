package com.ninevastudios.fancycards.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ninevastudios.fancycards.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DetailScreen(
    selectedCardId: Long
) {
    val viewModel = koinViewModel<MainViewModel>()
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "selectedCardId is $selectedCardId",
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Button(onClick = { viewModel.goBack() }) {
            Text(
                text = "Go to Main Screen"
            )
        }
    }
}