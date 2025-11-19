package com.ninevastudios.fancycards.data

import androidx.compose.ui.graphics.Color
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.getValue
import kotlin.random.Random

private const val TARGET_LARGE_IMAGE_WIDTH = 340
private const val TARGET_LARGE_IMAGE_HEIGHT = 545
private const val TARGET_SMALL_IMAGE_WIDTH = 300
private const val TARGET_SMALL_IMAGE_HEIGHT = 300

class DataInitializer(
    private val repository: FancyCardsRepository
) {

    private val job = SupervisorJob()
    private var dataScope: CoroutineScope? = null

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
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 4,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 5,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 6,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 7,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 8,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 9,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 10,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 11,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 12,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 13,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 14,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 15,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 16,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 17,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 18,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 19,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 20,
                number = DEFAULT_NUMBER_FOR_CARDS,
                hasGradient = true,
                hasRotationBySensor = true,
                isFavorite = false
            ),
        )
    }

    private val defaultBrands by lazy {
        listOf(
            Brand(
                brandId = 1,
                name = "Comfy",
                smallLogoUrl = "https://picsum.photos/id/26/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/26/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFF43b02a
            ),
            Brand(
                brandId = 2,
                name = "Epicentr",
                smallLogoUrl = "https://picsum.photos/id/165/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/165/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFF1b4a96
            ),
            Brand(
                brandId = 3,
                name = "Auchan",
                smallLogoUrl = "https://picsum.photos/id/63/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/63/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFdc000f
            ),
            Brand(
                brandId = 4,
                name = "Lifecell",
                smallLogoUrl = "https://picsum.photos/id/419/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/419/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFfdcb0a
            ),
            Brand(
                brandId = 5,
                name = "Ajax",
                smallLogoUrl = "https://picsum.photos/id/433/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/433/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 6,
                name = "Pravda",
                smallLogoUrl = "https://picsum.photos/id/972/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/972/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 7,
                name = "Sport Life",
                smallLogoUrl = "https://picsum.photos/id/912/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/912/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 8,
                name = "Кебабця",
                smallLogoUrl = "https://kebabtsia.com/wp-content/uploads/2024/03/logo.svg",
                largeLogoUrl = "https://kebabtsia.com/wp-content/uploads/2024/03/logo.svg",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 9,
                name = "LA П'ЄЦ",
                smallLogoUrl = "https://picsum.photos/id/951/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/951/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 10,
                name = "Silpo",
                smallLogoUrl = "https://picsum.photos/id/950/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/950/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 11,
                name = "ATB",
                smallLogoUrl = "https://picsum.photos/id/948/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/948/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 12,
                name = "Подорожник",
                smallLogoUrl = "https://picsum.photos/id/798/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/798/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 13,
                name = "Brand New Brand",
                smallLogoUrl = "https://picsum.photos/id/935/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/935/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 14,
                name = "IQ Pizza",
                smallLogoUrl = "https://picsum.photos/id/808/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/808/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 15,
                name = "Beer Set",
                smallLogoUrl = "https://picsum.photos/id/774/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/774/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 16,
                name = "Близенько",
                smallLogoUrl = "https://picsum.photos/id/788/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/788/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 17,
                name = "Uber",
                smallLogoUrl = "https://picsum.photos/id/855/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/855/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 18,
                name = "Bolt",
                smallLogoUrl = "https://picsum.photos/id/882/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/882/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 19,
                name = "Uklon",
                smallLogoUrl = "https://picsum.photos/id/825/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/825/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
                accentColor = 0xFFffffff
            ),
            Brand(
                brandId = 20,
                name = "Multiplex",
                smallLogoUrl = "https://picsum.photos/id/867/$TARGET_SMALL_IMAGE_WIDTH/$TARGET_SMALL_IMAGE_HEIGHT",
                largeLogoUrl = "https://picsum.photos/id/867/$TARGET_LARGE_IMAGE_WIDTH/$TARGET_LARGE_IMAGE_HEIGHT",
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

    fun initMockdata() {
        dataScope = CoroutineScope(Dispatchers.Default + job)
        dataScope?.launch {
            repository.addUser(defaultUser)
            repository.cacheActiveUser(defaultUser)
            repository.addCard(*defaultCards.toTypedArray())
            repository.addBrand(*defaultBrands.toTypedArray())
            repository.addCardBrandReference(*cardBrandReferences.toTypedArray())
        }
    }

    fun clear() {
        dataScope?.cancel()
        dataScope = null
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
