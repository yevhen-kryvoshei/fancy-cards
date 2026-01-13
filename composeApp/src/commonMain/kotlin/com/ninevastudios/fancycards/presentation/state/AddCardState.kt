package com.ninevastudios.fancycards.presentation.state

import com.ninevastudios.fancycards.data.Brand

data class AddCardState(
    val isNeedToScanCard: Boolean = true,
    val isCustomBrand : Boolean = false,
    val currentCardName: String? = null,
    val currentCardNumber: String? = null,
    val currentCardBrand: Brand? = null,
    val currentCardColor: Int? = null,
    val currentSelectedPage: Int = 0
)
