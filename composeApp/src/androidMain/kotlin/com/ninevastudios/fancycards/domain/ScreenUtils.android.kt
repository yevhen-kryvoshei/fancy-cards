package com.ninevastudios.fancycards.domain

import android.content.Context
import android.provider.Settings
import android.view.Window
import android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
import android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_OFF
import com.ninevastudios.fancycards.MainActivity

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class ScreenUtils(
    private val context: Context
) {
    actual fun setMaxScreenBrightness() {
        println("MY_LOG --- setMaxScreenBrightness")
        Settings.System.SCREEN_BRIGHTNESS
//        println("MY_LOG --- window: ${activity.window}")
//        activity.window.apply {
//            val layoutParams = attributes
//            layoutParams.screenBrightness = BRIGHTNESS_OVERRIDE_FULL
//        }
    }

    actual fun setNormalBrightness() {
        println("MY_LOG --- setNormalBrightness")
//        println("MY_LOG --- window: ${activity.window}")
//        activity.window.apply {
//            val layoutParams = attributes
//            layoutParams.screenBrightness = BRIGHTNESS_OVERRIDE_OFF
//        }
    }
}