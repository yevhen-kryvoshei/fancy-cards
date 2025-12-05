@file:OptIn(ExperimentalForeignApi::class)

package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_enter_number_manually
import fancycards.composeapp.generated.resources.btn_import_from_image
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import platform.AVFoundation.AVCaptureAutoFocusRangeRestrictionNear
import platform.AVFoundation.AVCaptureConnection
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureDevicePositionBack
import platform.AVFoundation.AVCaptureDevicePositionFront
import platform.AVFoundation.AVCaptureDeviceTypeBuiltInWideAngleCamera
import platform.AVFoundation.AVCaptureMetadataOutput
import platform.AVFoundation.AVCaptureMetadataOutputObjectsDelegateProtocol
import platform.AVFoundation.AVCaptureOutput
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureTorchModeAuto
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVMetadataMachineReadableCodeObject
import platform.AVFoundation.AVMetadataObjectTypeCodabarCode
import platform.AVFoundation.autoFocusRangeRestriction
import platform.AVFoundation.automaticallyEnablesLowLightBoostWhenAvailable
import platform.AVFoundation.defaultDeviceWithDeviceType
import platform.AVFoundation.isAutoFocusRangeRestrictionSupported
import platform.AVFoundation.isLowLightBoostSupported
import platform.AVFoundation.isTorchModeSupported
import platform.AVFoundation.torchMode
import platform.CoreGraphics.CGRectZero
import platform.QuartzCore.CALayer
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_get_current_queue
import platform.darwin.dispatch_get_main_queue
import qrscanner.ScannerCameraCoordinator
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

@Composable
actual fun ScannerView(
    paddingValues: PaddingValues,
    addCardViewModel: AddCardViewModel,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit
) {
    init(onScanSuccess, onScannedFailed)
    Box(
        modifier = Modifier
            .fillMaxSize(0.95f)
            .padding(paddingValues)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = 8.dp)
            ),
        contentAlignment = Alignment.Center,
    ) {
        UIKitView(
            modifier = Modifier.fillMaxSize(0.95f),
            factory = { uiView }
        )
        OverlayView(addCardViewModel)
    }
}

internal val captureSession = AVCaptureSession()

private val uiView = object : UIView(frame = CGRectZero.readValue()) {
    override fun layoutSubviews() {
        super.layoutSubviews()
        for (sublayer in layer.sublayers.orEmpty()) {
            if (sublayer is CALayer) {
                sublayer.setFrame(this.frame)
            }
        }
    }
}

private val previewLayer = AVCaptureVideoPreviewLayer().apply {
    uiView.layer.addSublayer(this)
    frame = uiView.layer.bounds
    videoGravity = AVLayerVideoGravityResizeAspectFill
}

private fun init(
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit
) {
    val captureDevice = prepareCaptureDevice()
    if (captureDevice == null) {
        println("MY_LOG --- captureDevice is null, aborting init()")
        return
    }
    val deviceInput = AVCaptureDeviceInput.deviceInputWithDevice(
        device = captureDevice,
        error = null
    )
    if (deviceInput == null) {
        println("MY_LOG --- deviceInput is null, aborting init()")
        return
    }

    prepareCaptureDevice(captureDevice = captureDevice)

    captureSession.addInput(deviceInput)

    val captureMetadataOutput = AVCaptureMetadataOutput()
    captureSession.addOutput(captureMetadataOutput)

    val analyzer = BarcodeAnalyzer({
        onScanSuccess.invoke(it)
        stopSession()
    }, {
        onScannedFailed.invoke(it)
        stopSession()
    })
    captureMetadataOutput.setMetadataObjectsDelegate(
        objectsDelegate = analyzer,
        queue = dispatch_get_main_queue(),
    )
    captureMetadataOutput.metadataObjectTypes = captureMetadataOutput.availableMetadataObjectTypes
    val types = captureMetadataOutput.availableMetadataObjectTypes
    println("MY_LOG --- types: $types")
    val delegates = captureMetadataOutput.metadataObjectsDelegate
    println("MY_LOG --- delegates: $delegates")

    previewLayer.apply {
        setVideoGravity(videoGravity = AVLayerVideoGravityResizeAspectFill)
        setSession(session = captureSession)
    }
    startSession()
}

private fun startSession() {
    captureSession.startRunning()
}

private fun stopSession() {
    captureSession.stopRunning()
}

private fun prepareCaptureDevice(): AVCaptureDevice? {
    return AVCaptureDevice.defaultDeviceWithDeviceType(
        deviceType = AVCaptureDeviceTypeBuiltInWideAngleCamera,
        mediaType = AVMediaTypeVideo,
        position = AVCaptureDevicePositionBack,
    )
}

private fun prepareCaptureDevice(
    captureDevice: AVCaptureDevice,
) {
    captureDevice.lockForConfiguration(null)

    if (captureDevice.isAutoFocusRangeRestrictionSupported()) {
        captureDevice.autoFocusRangeRestriction = AVCaptureAutoFocusRangeRestrictionNear
    }
    if (captureDevice.isLowLightBoostSupported()) {
        captureDevice.automaticallyEnablesLowLightBoostWhenAvailable = true
    }
    if (captureDevice.isTorchModeSupported(AVCaptureTorchModeAuto)) {
        captureDevice.torchMode = AVCaptureTorchModeAuto
    }

    captureDevice.unlockForConfiguration()
}

private class BarcodeAnalyzer(
    private val onScanSuccess: (String) -> Unit,
    private val onScannedFailed: (String) -> Unit
) : NSObject(),
    AVCaptureMetadataOutputObjectsDelegateProtocol {
    override fun captureOutput(
        output: AVCaptureOutput,
        didOutputMetadataObjects: List<*>,
        fromConnection: AVCaptureConnection
    ) {
        println("MY_LOG --- BarcodeAnalyzer iOS, captureOutput")
        for (metadata in didOutputMetadataObjects) {
            if (metadata !is AVMetadataMachineReadableCodeObject) continue
            val barcode = previewLayer.transformedMetadataObjectForMetadataObject(
                metadataObject = metadata
            ) as? AVMetadataMachineReadableCodeObject
            onScanSuccess.invoke(barcode?.stringValue.orEmpty())
            println("MY_LOG --- BarcodeAnalyzer iOS, onScanSuccess: $barcode")
        }
    }
}

@Composable
private fun OverlayView(
    addCardViewModel: AddCardViewModel
) {
    val cardShape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            Modifier.fillMaxHeight(0.8f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .padding(24.dp)
                    .border(width = 2.dp, color = Color.White, shape = cardShape)
                    .aspectRatio(1.6f),
                colors = CardDefaults.cardColors().copy(containerColor = Color.Transparent)
            ) {
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(bottom = 16.dp)
                .background(color = Color.Transparent),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            TextButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(8.dp)
                    .background(color = Color.White, RoundedCornerShape(12.dp)),
                onClick = {

                },
            ) {
                Text(
                    text = stringResource(Res.string.btn_import_from_image),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
                )
            }
            TextButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(8.dp)
                    .background(color = Color.White, RoundedCornerShape(12.dp)),
                onClick = {
                    addCardViewModel.setNeedToScanCard(false)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.btn_enter_number_manually),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
                )
            }
        }
    }
}
