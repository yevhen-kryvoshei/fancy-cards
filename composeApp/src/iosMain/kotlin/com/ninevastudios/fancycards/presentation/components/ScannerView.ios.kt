@file:OptIn(ExperimentalForeignApi::class)

package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import com.ninevastudios.fancycards.domain.allFormats
import com.ninevastudios.fancycards.domain.asFormat
import com.ninevastudios.fancycards.domain.toMetadataObjectTypes
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.readValue
import platform.AVFoundation.AVCaptureAutoFocusRangeRestrictionNear
import platform.AVFoundation.AVCaptureConnection
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureDevicePositionBack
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
import platform.AVFoundation.autoFocusRangeRestriction
import platform.AVFoundation.automaticallyEnablesLowLightBoostWhenAvailable
import platform.AVFoundation.defaultDeviceWithDeviceType
import platform.AVFoundation.isAutoFocusRangeRestrictionSupported
import platform.AVFoundation.isLowLightBoostSupported
import platform.AVFoundation.isTorchModeSupported
import platform.AVFoundation.torchMode
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSError
import platform.QuartzCore.CALayer
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun ScannerView(
    paddingValues: PaddingValues,
    addCardViewModel: AddCardViewModel,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit,
) {
    init(onScanSuccess, onScannedFailed)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center,
    ) {
        UIKitView(
            modifier = Modifier.fillMaxSize(),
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
    captureSession.beginConfiguration()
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

    if (captureSession.canAddInput(deviceInput)) {
        captureSession.addInput(deviceInput)
    }

    val captureMetadataOutput = AVCaptureMetadataOutput()
    if (captureSession.canAddOutput(captureMetadataOutput)) {
        captureSession.addOutput(captureMetadataOutput)
    }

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
    //TODO need to retest this line, prone to crashing
    captureMetadataOutput.metadataObjectTypes = allFormats.toMetadataObjectTypes()

    previewLayer.apply {
        setVideoGravity(videoGravity = AVLayerVideoGravityResizeAspectFill)
        setSession(session = captureSession)
    }
    captureSession.commitConfiguration()
    startSession()
}

private fun startSession() {
    captureSession.startRunning()
}

private fun stopSession() {
    captureSession.stopRunning()
}

private fun prepareCaptureDevice(): AVCaptureDevice? {
    val captureDevice = AVCaptureDevice.defaultDeviceWithDeviceType(
        deviceType = AVCaptureDeviceTypeBuiltInWideAngleCamera,
        mediaType = AVMediaTypeVideo,
        position = AVCaptureDevicePositionBack,
    )
    memScoped {
        captureDevice?.let {
            val errorPointer = alloc<ObjCObjectVar<NSError?>>()
            captureDevice.lockForConfiguration(errorPtr)
            if (errorPointer.value != null) return@memScoped

            if (captureDevice.isAutoFocusRangeRestrictionSupported()) {
                captureDevice.autoFocusRangeRestriction = AVCaptureAutoFocusRangeRestrictionNear
            }
            if (captureDevice.isLowLightBoostSupported()) {
                captureDevice.automaticallyEnablesLowLightBoostWhenAvailable = true
            }
            captureDevice.unlockForConfiguration()
        }
    }
    return captureDevice
}

private fun prepareCaptureDevice(
    captureDevice: AVCaptureDevice,
) {
    //TODO need to retest this part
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
        println("MY_LOG --- output: $output")
        for (metadata in didOutputMetadataObjects) {
            if (metadata !is AVMetadataMachineReadableCodeObject) continue
            if (metadata.type.asFormat in allFormats) {
                val barcode = previewLayer.transformedMetadataObjectForMetadataObject(
                    metadataObject = metadata
                ) as? AVMetadataMachineReadableCodeObject
                onScanSuccess.invoke(barcode?.stringValue.orEmpty())
                println("MY_LOG --- BarcodeAnalyzer iOS, onScanSuccess: $barcode")
            }
        }
    }
}
