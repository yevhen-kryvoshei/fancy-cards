package com.ninevastudios.fancycards.presentation.screen.addcard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ninevastudios.fancycards.domain.CameraPermissionStatus
import com.ninevastudios.fancycards.domain.checkCameraPermission
import com.ninevastudios.fancycards.domain.requestCameraPermission
import com.ninevastudios.fancycards.presentation.components.ScannerView
import com.ninevastudios.fancycards.presentation.navigation.rememberSettingsController
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_enter_number_manually
import fancycards.composeapp.generated.resources.label_grand_camera_permission
import fancycards.composeapp.generated.resources.label_request_camera_permission
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScanCardScreen(
    paddingValues: PaddingValues,
    mainViewModel: MainViewModel,
    addCardViewModel: AddCardViewModel,
) {
    mainViewModel.setUiStateToScanCard()
    val onScanSuccess: (String?) -> Unit = {
        addCardViewModel.setCurrentCardNumber(it)
    }
    val onScannedFailed: (String) -> Unit = {
        addCardViewModel.setCurrentCardNumber(null)
    }

    val lastCameraPermissionStatus = checkCameraPermission()
    var currentCameraPermissionStatus by remember { mutableStateOf(lastCameraPermissionStatus) }
    var needToCheckPermission by remember { mutableStateOf(true) }

    when (currentCameraPermissionStatus) {
        CameraPermissionStatus.GRANTED -> {
            ScannerView(
                paddingValues,
                mainViewModel,
                onScanSuccess,
                onScannedFailed
            )
        }
        else -> {
            requestCameraPermission {
                if (needToCheckPermission) {
                    currentCameraPermissionStatus = it
                    needToCheckPermission = false
                }
            }
            NoCameraPermissionView(mainViewModel)
        }
    }
}

@Composable
private fun NoCameraPermissionView(
    mainViewModel: MainViewModel
) {
    val settingsState = rememberSettingsController()

    Column(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .padding(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.label_grand_camera_permission)
        )
        TextButton(
            onClick = {
                settingsState.open()
            }
        ) {
            Text(
                text = stringResource(Res.string.label_request_camera_permission)
            )
        }
        TextButton(
            modifier = Modifier
                .padding(8.dp),
            onClick = {
                mainViewModel.goToCardConfirmationScreen()
            }
        ) {
            Text(
                text = stringResource(Res.string.btn_enter_number_manually),
            )
        }
    }
}
