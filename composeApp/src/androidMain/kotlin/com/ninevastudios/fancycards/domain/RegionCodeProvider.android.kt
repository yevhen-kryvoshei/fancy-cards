package com.ninevastudios.fancycards.domain

import java.util.Locale

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RegionCodeProvider {
    actual fun getRegionCode(): String? {
        return Locale.getDefault().country
    }
}