package com.ninevastudios.fancycards.domain

import android.app.Activity
import android.content.Context
import android.provider.Settings
import android.view.Window
import android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
import android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
import android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_OFF
import com.ninevastudios.fancycards.MainActivity
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class ScreenUtils(
    private val activity: MainActivity
) {
    actual fun setMaxScreenBrightness() {
        println("MY_LOG --- setMaxScreenBrightness")
        println("MY_LOG --- activity: ${activity}")
        println("MY_LOG --- screenBrightness BEFORE: ${activity.window.attributes.screenBrightness}")

        activity.window.apply {
            attributes.screenBrightness = BRIGHTNESS_OVERRIDE_FULL
        }
        println("MY_LOG --- screenBrightness AFTER: ${activity.window.attributes.screenBrightness}")
    }

    actual fun setNormalBrightness() {
        println("MY_LOG --- setNormalBrightness")
        activity.window.apply {
            attributes.screenBrightness = BRIGHTNESS_OVERRIDE_NONE
        }
    }
}