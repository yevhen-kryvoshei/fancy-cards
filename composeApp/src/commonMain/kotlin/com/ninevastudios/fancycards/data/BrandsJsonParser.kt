package com.ninevastudios.fancycards.data

import kotlinx.serialization.Serializable

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
class BrandsJsonParser {
    fun getDataFromAsset(): Collection<LocalBrand> {
        return emptyList()
    }
}

@Serializable
data class LocalBrand(
    val id: String,
    val name: String,
    val region: String,
    val logoReference: String,
    val logoAspectRation: Double,
    val localBrandColor: LocalBrandColor
)

@Serializable
data class LocalBrandColor(
    val r: Int,
    val g: Int,
    val b: Int,
    val a: Int
)