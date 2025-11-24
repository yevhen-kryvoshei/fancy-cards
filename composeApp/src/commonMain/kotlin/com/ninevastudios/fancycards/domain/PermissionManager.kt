package com.ninevastudios.fancycards.domain

import androidx.compose.runtime.Composable

@Composable
internal expect fun checkCameraPermission(): CameraPermissionStatus

@Composable
internal expect fun requestCameraPermission(
    onPermissionResult: (CameraPermissionStatus) -> Unit
)

enum class CameraPermissionStatus {
    GRANTED,
    DENIED,
    NOT_DETERMINED,
    RESTRICTED // iOS specific
}
