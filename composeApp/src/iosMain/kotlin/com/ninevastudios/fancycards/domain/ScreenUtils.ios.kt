package com.ninevastudios.fancycards.domain

import platform.UIKit.UIScreen

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class ScreenUtils {
    actual fun setMaxScreenBrightness() {
        UIScreen.mainScreen.brightness = 1.0
    }

    actual fun setNormalBrightness() {
        UIScreen.mainScreen.brightness = 0.5
    }
}
