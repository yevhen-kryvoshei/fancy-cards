package com.ninevastudios.fancycards.domain

import com.ninevastudios.fancycards.data.Brand
import com.ninevastudios.fancycards.data.CardWithBrand
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.allDrawableResources
import org.jetbrains.compose.resources.DrawableResource

fun CardWithBrand.getLogoRes(): DrawableResource? {
    return this.brand.getLogoRes()
}

fun Brand.getLogoRes() : DrawableResource? {
    val logoFileName = this.logoReference
    val cardLogo = Res.allDrawableResources.firstNotNullOfOrNull { entry ->
        entry.value.takeIf { entry.key.contains(other = logoFileName, ignoreCase = true) }
    }
    return cardLogo
}
