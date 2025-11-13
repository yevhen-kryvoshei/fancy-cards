package com.ninevastudios.fancycards

import androidx.compose.ui.window.ComposeUIViewController
import com.ninevastudios.fancycards.domain.ScreenUtils

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) {
    App(ScreenUtils())
}