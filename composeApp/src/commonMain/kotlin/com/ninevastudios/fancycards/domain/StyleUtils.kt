package com.ninevastudios.fancycards.domain

import androidx.compose.ui.graphics.Color

private fun Color.darken(darkenBy: Float = 0.3f, alpha: Float = 0.3f) = copy(
    red = red * darkenBy,
    green = green * darkenBy,
    blue = blue * darkenBy,
    alpha = alpha * alpha
)
