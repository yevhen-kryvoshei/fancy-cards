package com.ninevastudios.fancycards.data

import androidx.compose.ui.graphics.Color
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.getValue
import kotlin.random.Random

class DataInitializer(
    private val repository: FancyCardsRepository
) {

    private val job = SupervisorJob()
    private val dataScope = CoroutineScope(Dispatchers.Default + job)

    private val defaultUser by lazy {
        User(
            userId = DEFAULT_USER_ID,
            name = "John Doe",
            imageUri = null
        )
    }

    private val defaultCards by lazy {
        listOf(
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 1,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = true
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 2,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = true
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 3,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = true
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 4,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = true
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 5,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = true
            ),
        )
    }

    private val defaultBrands by lazy {
        listOf(
            Brand(
                brandId = 1,
                name = "Comfy",
                logoUri = "https://picsum.photos/id/26/220/350",
                accentColor = 0xFF43b02a
            ),
            Brand(
                brandId = 2,
                name = "Epicentr",
                logoUri = "https://picsum.photos/id/165/220/350",
                accentColor = 0xFF1b4a96
            ),
            Brand(
                brandId = 3,
                name = "Auchan",
                logoUri = "https://picsum.photos/id/63/220/350",
                accentColor = 0xFFdc000f
            ),
            Brand(
                brandId = 4,
                name = "Lifecell",
                logoUri = "https://picsum.photos/id/419/220/350",
                accentColor = 0xFFfdcb0a
            ),
            Brand(
                brandId = 5,
                name = "Ajax",
                logoUri = "https://picsum.photos/id/433/220/350",
                accentColor = 0xFFffffff
            ),
        )
    }

    private val cardBrandReferences: List<CardBrandCrossRef> by lazy {
        val refMutableList = mutableListOf<CardBrandCrossRef>()
        defaultCards.forEachIndexed { index, card ->
            refMutableList.add(index, CardBrandCrossRef(card.cardId, defaultBrands[index].brandId))
        }
        refMutableList.toList()
    }

    fun init() {
        dataScope.launch {
            repository.addUser(defaultUser)
            repository.cacheActiveUser(defaultUser)
            repository.addCard(*defaultCards.toTypedArray())
            repository.addBrand(*defaultBrands.toTypedArray())
            repository.addCardBrandReference(*cardBrandReferences.toTypedArray())
        }
    }

    private fun newRandomARGBColor(): Color {
        return Color(
            red = Random(1).nextInt(256),
            green = Random(1).nextInt(256),
            blue = Random(1).nextInt(256),
            alpha = 255
        )
    }

    companion object {
        private const val DEFAULT_USER_ID = 0L
        private const val DEFAULT_NUMBER_FOR_CARDS =
            "012345678905" // This is real a barcode for Top Job Bleach Low-Strength :)
    }
}
