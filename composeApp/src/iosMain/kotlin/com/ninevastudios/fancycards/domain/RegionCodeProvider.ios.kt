package com.ninevastudios.fancycards.domain

import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RegionCodeProvider {
    actual fun getRegionCode(): String? {
        return NSLocale.currentLocale.countryCode
    }
}
