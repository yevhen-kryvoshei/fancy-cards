package com.ninevastudios.fancycards.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel

@Composable
expect fun ScannerView(
    paddingValues: PaddingValues,
    mainViewModel: MainViewModel,
    onScanSuccess: (String) -> Unit,
    onScannedFailed: (String) -> Unit,
)
