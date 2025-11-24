package com.ninevastudios.fancycards.domain

import androidx.compose.runtime.Composable
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType

@Composable
internal actual fun checkCameraPermission(): CameraPermissionStatus {
    return when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
        AVAuthorizationStatusAuthorized -> CameraPermissionStatus.GRANTED
        AVAuthorizationStatusDenied -> CameraPermissionStatus.DENIED
        AVAuthorizationStatusRestricted -> CameraPermissionStatus.RESTRICTED
        AVAuthorizationStatusNotDetermined -> CameraPermissionStatus.NOT_DETERMINED
        else -> CameraPermissionStatus.DENIED
    }
}

@Composable
internal actual fun requestCameraPermission(
    onPermissionResult: (CameraPermissionStatus) -> Unit
) {
    AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
        if (granted) {
            onPermissionResult(CameraPermissionStatus.GRANTED)
        } else {
            onPermissionResult(CameraPermissionStatus.DENIED)
        }
    }
}
