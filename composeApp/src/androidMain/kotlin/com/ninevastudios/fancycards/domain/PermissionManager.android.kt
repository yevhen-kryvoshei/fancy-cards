package com.ninevastudios.fancycards.domain

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

@Composable
internal actual fun checkCameraPermission(): CameraPermissionStatus {
    return when (ContextCompat.checkSelfPermission(
        LocalContext.current,
        Manifest.permission.CAMERA
    )) {
        PackageManager.PERMISSION_GRANTED -> CameraPermissionStatus.GRANTED
        else -> CameraPermissionStatus.DENIED
    }
}

@Composable
internal actual fun requestCameraPermission(
    onPermissionResult: (CameraPermissionStatus) -> Unit
) {
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted) {
            onPermissionResult(CameraPermissionStatus.GRANTED)
        } else {
            onPermissionResult(CameraPermissionStatus.DENIED)
        }
    }
    LaunchedEffect(Unit) {
        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
}
