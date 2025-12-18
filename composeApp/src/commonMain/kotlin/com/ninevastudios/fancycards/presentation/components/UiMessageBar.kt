package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.ninevastudios.fancycards.presentation.state.TextMessage
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun UiMessageBar(
    snackBarHostState: SnackbarHostState,
    viewModel: MainViewModel
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var currentMessageRes by remember { mutableStateOf<StringResource?>(null) }

    LaunchedEffect(Unit) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collectLatest { event ->
                when (event) {
                    is TextMessage -> {
                        currentMessageRes = event.messageRes
                    }
                }
            }
        }
    }

    val currentMessage = currentMessageRes?.let { stringResource(it) }

    LaunchedEffect(currentMessageRes) {
        if (!currentMessage.isNullOrEmpty()) {
            snackBarHostState.showSnackbar(
                message = currentMessage,
                duration = SnackbarDuration.Short
            )
            currentMessageRes = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        contentAlignment = Alignment.BottomCenter
    ) {
        SnackbarHost(
            modifier = Modifier
                .wrapContentHeight()
                .padding(vertical = 32.dp, horizontal = 16.dp)
                .padding(WindowInsets.ime.asPaddingValues()),
            hostState = snackBarHostState,
            snackbar = {
                if (!currentMessage.isNullOrEmpty()) {
                    Snackbar {
                        Text(text = currentMessage)
                    }
                }
            }
        )
    }
}
