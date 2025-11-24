package com.ninevastudios.fancycards.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun ScannerView(
    modifier: Modifier,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit
) {
}