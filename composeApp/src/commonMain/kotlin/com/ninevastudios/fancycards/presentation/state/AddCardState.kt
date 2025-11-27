package com.ninevastudios.fancycards.presentation.state

import androidx.compose.ui.graphics.Color
import com.ninevastudios.fancycards.data.Brand

data class AddCardState(
    var isNeedToScanCard: Boolean = true,
    val currentCardName: String? = null,
    val currentCardNumber: String? = null,
    val currentCardBrand: Brand? = null,
    val currentCardColor: Long? = null
)
