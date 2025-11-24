package com.ninevastudios.fancycards.presentation.navigation

import androidx.compose.runtime.Composable
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

@Composable
internal actual fun SettingsController(state: SettingsState) {
    if (state.isSettingsOpen) {
        val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)

        if (settingsUrl != null && UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
            UIApplication.sharedApplication.openURL(settingsUrl)
        }
        state.close()
    }
}
