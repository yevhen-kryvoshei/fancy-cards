@file:Suppress("COMPOSE_APPLIER_CALL_MISMATCH")

package com.ninevastudios.fancycards.presentation.components

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.ninevastudios.fancycards.domain.allFormats
import com.ninevastudios.fancycards.domain.asFormat
import com.ninevastudios.fancycards.domain.toBarcodeScannerOptions
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel

@Composable
actual fun ScannerView(
    paddingValues: PaddingValues,
    addCardViewModel: AddCardViewModel,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit,
) {
    val localContext = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember {
        ProcessCameraProvider.getInstance(localContext)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            modifier = Modifier,
            factory = { context ->
                val imageAnalysis = prepareImageAnalysisCase(
                    context,
                    onScanSuccess,
                    onScannedFailed
                )
                val cameraSelector = prepareCameraSelector()
                val previewView = PreviewView(context)
                val preview = Preview.Builder().build()
                preview.surfaceProvider = previewView.surfaceProvider
                runCatching {
                    with(cameraProviderFuture.get()) {
                        unbindAll()
                        bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    }
                }.onFailure {
                    Log.e("CAMERA", "Camera bind error ${it.localizedMessage}", it)
                }

                previewView
            }
        )
        OverlayView(addCardViewModel, paddingValues)
    }
}

private fun prepareImageAnalysisCase(
    context: Context,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit
): ImageAnalysis {
    val resolutionSelector = ResolutionSelector.Builder()
        .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
        .setAllowedResolutionMode(ResolutionSelector.PREFER_HIGHER_RESOLUTION_OVER_CAPTURE_RATE)
        .build()
    val imageAnalysis = ImageAnalysis.Builder()
        .setResolutionSelector(resolutionSelector)
        .build()

    imageAnalysis.setAnalyzer(
        ContextCompat.getMainExecutor(context),
        BarcodeAnalyzer(
            onScanSuccess = {
                onScanSuccess.invoke(it)
            },
            onScannedFailed = {
                onScannedFailed.invoke(it)
            }
        )
    )

    return imageAnalysis
}

private fun prepareCameraSelector(): CameraSelector {
    val cameraSelector = CameraSelector.Builder()
        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
        .build()
    return cameraSelector
}

private class BarcodeAnalyzer(
    private val onScanSuccess: (String) -> Unit,
    private val onScannedFailed: (String) -> Unit
) : ImageAnalysis.Analyzer {

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(allFormats.toBarcodeScannerOptions() ?: Barcode.FORMAT_ALL_FORMATS)
            .build()
        val scanner = BarcodeScanning.getClient(options)

        imageProxy.image?.let { image ->
            scanner.process(
                InputImage.fromMediaImage(
                    image,
                    imageProxy.imageInfo.rotationDegrees
                )
            ).addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    val barcodeFormat = barcode.format.asFormat
                    if (barcodeFormat in allFormats) {
                        barcodes.takeIf { it.isNotEmpty() }
                            ?.mapNotNull { it.rawValue }
                            ?.joinToString { "," }
                            ?.let {
                                onScanSuccess(it)
                                scanner.close()
                            }
                    }
                }
            }.addOnCompleteListener {
                imageProxy.close()
            }.addOnFailureListener {
                onScannedFailed(it.message.orEmpty())
                scanner.close()
            }.addOnCanceledListener {
                scanner.close()
            }
        }
    }
}
