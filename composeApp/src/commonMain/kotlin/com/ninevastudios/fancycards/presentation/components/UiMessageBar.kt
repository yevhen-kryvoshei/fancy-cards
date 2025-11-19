package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun UiMessageBar(
    snackBarHostState: SnackbarHostState,
    viewModel: MainViewModel,
    paddingValues: PaddingValues) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userMessage = uiState.userMessage
    val coroutineScope = rememberCoroutineScope()

    if (userMessage != null) {
        coroutineScope.launch {
            val result = snackBarHostState.showSnackbar(
                message = userMessage,
                duration = SnackbarDuration.Short
            )
            viewModel.onUserMessageShown()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            contentAlignment = (Alignment.BottomCenter)
        ) {
            SnackbarHost(
                modifier = Modifier
                    .wrapContentHeight()
                    .padding(bottom = paddingValues.calculateBottomPadding()),
                hostState = snackBarHostState,
                snackbar = {
                    Snackbar() {
                        Text(text = userMessage)
                    }
                }
            )
        }
    }
}
