package com.ninevastudios.fancycards.domain

import android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
import android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
import com.ninevastudios.fancycards.MainActivity

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class ScreenUtils(
    private val activity: MainActivity
) {
    actual fun setMaxScreenBrightness() {
        val params = activity.window.attributes
        params.screenBrightness = BRIGHTNESS_OVERRIDE_FULL
        activity.window.attributes = params
    }

    actual fun setNormalBrightness() {
        val params = activity.window.attributes
        params.screenBrightness = BRIGHTNESS_OVERRIDE_NONE
        activity.window.attributes = params
    }
}
