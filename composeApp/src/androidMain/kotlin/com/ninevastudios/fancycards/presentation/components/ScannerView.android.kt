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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.btn_enter_number_manually
import fancycards.composeapp.generated.resources.btn_import_from_image
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun ScannerView(
    paddingValues: PaddingValues,
    addCardViewModel: AddCardViewModel,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit
) {
    val localContext = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember {
        ProcessCameraProvider.getInstance(localContext)
    }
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
        OverlayView(addCardViewModel)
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

private class BarcodeAnalyzer(
    private val onScanSuccess: (String) -> Unit,
    private val onScannedFailed: (String) -> Unit
) : ImageAnalysis.Analyzer {

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        val scanner = BarcodeScanning.getClient(options)

        imageProxy.image?.let { image ->
            scanner.process(
                InputImage.fromMediaImage(
                    image,
                    imageProxy.imageInfo.rotationDegrees
                )
            )
                .addOnSuccessListener { barcodes ->
                    barcodes.takeIf { it.isNotEmpty() }
                        ?.mapNotNull { it.rawValue }
                        ?.joinToString { "," }
                        ?.let {
                            onScanSuccess(it)
                            scanner.close()
                        }
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
                .addOnFailureListener {
                    onScannedFailed(it.message.orEmpty())
                    scanner.close()
                }
                .addOnCanceledListener { }
        }
    }
}
