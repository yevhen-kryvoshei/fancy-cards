package com.ninevastudios.fancycards.presentation.components

import android.content.Context
import android.graphics.Color
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executor

actual class PlatformCameraView(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val config: CameraConfig,
) {

    private val cameraController: LifecycleCameraController = LifecycleCameraController(context)
    private val mainExecutor: Executor = ContextCompat.getMainExecutor(context)
    private val previewView: PreviewView = PreviewView(context).apply {
        setBackgroundColor(Color.TRANSPARENT)
        scaleType = PreviewView.ScaleType.FILL_CENTER
        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
    }

    private fun onPermissionGranted() {
        cameraController.bindToLifecycle(lifecycleOwner)
        previewView.controller = cameraController
        previewView.invalidate()
        init()
    }

    @OptIn(ExperimentalGetImage::class)
    private fun init() {
        cameraController.enableTorch(config.enableTorch)
        cameraController.cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        val options = BarcodeScannerOptions.Builder()
            .setExecutor(mainExecutor)
            .setBarcodeFormats(Barcode.FORMAT_CODABAR)
            .build()

        val scanner = BarcodeScanning.getClient(options)
        cameraController.setImageAnalysisAnalyzer(mainExecutor) { imageProxy ->
            imageProxy.image?.let { image ->
                scanner.process(InputImage.fromMediaImage(image, imageProxy.imageInfo.rotationDegrees))
                    .addOnSuccessListener {  }
                    .addOnCompleteListener {  }
                    .addOnFailureListener {  }
                    .addOnCanceledListener {  }
            }
        }
    }

}

data class CameraConfig(
    val enableTorch: Boolean = false
)