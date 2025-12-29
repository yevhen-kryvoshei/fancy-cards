package com.ninevastudios.fancycards.domain

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

@Composable
actual fun isDarkThemeAvailable(): Boolean {
    return isSystemInDarkTheme()
}
