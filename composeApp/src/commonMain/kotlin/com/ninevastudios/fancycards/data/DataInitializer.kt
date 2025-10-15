package com.ninevastudios.fancycards.data

import com.ninevastudios.fancycards.domain.FancyCardsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.getValue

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
                number = DEFAULT_NUMBER_FOR_CARDS
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 2,
                number = DEFAULT_NUMBER_FOR_CARDS
            ),
            Card(
                ownerId = DEFAULT_USER_ID,
                cardId = 3,
                number = DEFAULT_NUMBER_FOR_CARDS
            ),
        )
    }

    private val defaultBrands by lazy {
        listOf(
            Brand(
                brandId = 1,
                name = "1",
                logoUri = "https://picsum.photos/200/300"
            ),
            Brand(
                brandId = 2,
                name = "2",
                logoUri = "https://picsum.photos/200/300"
            ),
            Brand(
                brandId = 3,
                name = "3",
                logoUri = "https://picsum.photos/200/300"
            ),
            Brand(
                brandId = 4,
                name = "4",
                logoUri = "https://picsum.photos/200/300"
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

    companion object {
        private const val DEFAULT_USER_ID = 0L
        private const val DEFAULT_NUMBER_FOR_CARDS =
            "012345678905" // This is real a barcode for Top Job Bleach Low-Strength :)
    }
}