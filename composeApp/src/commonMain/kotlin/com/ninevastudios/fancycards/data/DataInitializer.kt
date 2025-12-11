package com.ninevastudios.fancycards.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.ninevastudios.fancycards.domain.RegionCodeProvider
import fancycards.composeapp.generated.resources.Res
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class DataInitializer(
    private val repository: FancyCardsRepository,
    private val regionCodeProvider: RegionCodeProvider
) {

    private val job = SupervisorJob()
    private var dataScope: CoroutineScope? = null

    private val defaultUser by lazy {
        User(
            userId = 0L,
            name = "John Doe",
            imageUri = null,
            countryCode = "AA"
        )
    }

    fun clear() {
        dataScope?.cancel()
        dataScope = null
    }

    fun initData() {
        if (dataScope == null) {
            dataScope = CoroutineScope(Dispatchers.IO + job)
        }
        dataScope?.launch {
            var currentUser = repository.getCurrentUser().first()
            if (currentUser == null) {
                repository.addUser(defaultUser)
                repository.cacheActiveUser(defaultUser)
                currentUser = defaultUser
            }
            val currentCountryCode = regionCodeProvider.getRegionCode()
            if (currentCountryCode != null) {
                if (currentUser.countryCode != currentCountryCode) {
                    repository.updateCurrentUser(
                        user = currentUser.copy(
                            countryCode = currentCountryCode
                        )
                    )
                    val jsonString = Res.readBytes("files/localized_brands.json").decodeToString()
                    val localBrands = Json.decodeFromString<List<LocalBrand>>(jsonString)
                        .filter { it -> it.region == currentCountryCode }
                    repository.addBrand(*localBrands.toBrandsList().toTypedArray())
                }
            }
        }
    }
}

@Serializable
data class LocalBrand(
    val id: String,
    val name: String,
    val region: String,
    val logoReference: String,
    val logoAspectRatio: Double,
    val color: LocalBrandColor
)

fun List<LocalBrand>.toBrandsList(): List<Brand> {
    val result = mutableListOf<Brand>()
    this.forEach {
        result.add(it.toBrand())
    }
    return result
}

fun LocalBrand.toBrand() = Brand(
    brandId = this.id,
    name = this.name,
    logoReference = "${this.logoReference.removeSuffix(".png")}",
    accentColor = this.getColor()
)

fun LocalBrand.getColor() = Color(
    this.color.r,
    this.color.g,
    this.color.b,
    this.color.a
).toArgb()

@Serializable
data class LocalBrandColor(
    @SerialName("R") val r: Int,
    @SerialName("G") val g: Int,
    @SerialName("B") val b: Int,
    @SerialName("A") val a: Int
)
