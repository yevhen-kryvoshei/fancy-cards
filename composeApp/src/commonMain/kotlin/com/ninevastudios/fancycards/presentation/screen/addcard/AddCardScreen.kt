package com.ninevastudios.fancycards.presentation.screen.addcard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ninevastudios.fancycards.domain.CameraPermissionStatus
import com.ninevastudios.fancycards.domain.checkCameraPermission
import com.ninevastudios.fancycards.domain.requestCameraPermission
import com.ninevastudios.fancycards.presentation.components.ScannerView
import com.ninevastudios.fancycards.presentation.navigation.rememberSettingsController
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddCardScreen(
    viewModel: MainViewModel
) {
    println("MY_LOG --- AddCardScreen ---")
    viewModel.setUiStateToAddCard()
    val addCardViewModel = koinViewModel<AddCardViewModel>()
    val uiState by addCardViewModel.uiState.collectAsStateWithLifecycle()
    val lastCameraPermissionStatus = checkCameraPermission()
    var currentCameraPermissionStatus by remember { mutableStateOf(lastCameraPermissionStatus) }
    var needToCheckPermission by remember { mutableStateOf(true) }
    when (currentCameraPermissionStatus) {
        CameraPermissionStatus.GRANTED -> {
            if (uiState.isNeedToScanCard) {
                ScannerView(Modifier, {}, {})
            } else {
                CardDataInputView()
            }
        }

        else -> {
            requestCameraPermission() {
                if (needToCheckPermission) {
                    currentCameraPermissionStatus = it
                    needToCheckPermission = false
                }
            }
            NoCameraPermissionView()
        }
    }
}

@Composable
private fun CardDataInputView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

    }
}

@Composable
private fun NoCameraPermissionView() {
    val settingsState = rememberSettingsController()

    Column(Modifier.fillMaxWidth(0.9f)) {
        Text(
            text = "Grant camera permission to scan barcode"
        )
        TextButton(
            onClick = {
                settingsState.open()
            }
        ) {
            Text(
                text = "Request camera permission"
            )
        }
    }
}