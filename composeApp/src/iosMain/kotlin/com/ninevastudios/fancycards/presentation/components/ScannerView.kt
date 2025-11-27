package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel

@Composable
actual fun ScannerView(
    paddingValues: PaddingValues,
    addCardViewModel: AddCardViewModel,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit
) {
}