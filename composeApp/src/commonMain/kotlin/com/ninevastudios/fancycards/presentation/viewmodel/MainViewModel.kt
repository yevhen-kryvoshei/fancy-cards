package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.data.Brand
import com.ninevastudios.fancycards.data.Card
import com.ninevastudios.fancycards.data.CardBrandCrossRef
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.data.DataInitializer
import com.ninevastudios.fancycards.data.FancyCardsRepository
import com.ninevastudios.fancycards.domain.RotationSensorManager
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.state.MainScreenState
import com.ninevastudios.fancycards.presentation.state.SensorDataState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MainViewModel(
    private val navigator: Navigator,
    private val repository: FancyCardsRepository,
    private val rotationManager: RotationSensorManager,
    private val dataInitializer: DataInitializer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainScreenState())
    val uiState = _uiState.asStateFlow()

    private val _rotationDataState = MutableStateFlow(SensorDataState())
    val rotationDataState = _rotationDataState.asStateFlow()

    private val saveMutex = Mutex()
    private var isSaving = false

    init {
        getCardsData()
        getAllBrands()
    }

    fun addCardWithExistingBrand(
        cardName: String,
        cardNumber: String,
        brand: Brand
    ) {
        viewModelScope.launch {
            val user = repository.getCurrentUser().first() ?: run {
                showUserMessage("No user available")
                return@launch
            }
            val state = _uiState.value
            val cardId = state.allUserCards.size.plus(1).toLong()
            val newCard = Card(cardId, user.userId, cardNumber, cardName)
            addNewCard(newCard, brand) // suspend call
        }
//        viewModelScope.launch {
//            repository.getCurrentUser().first()?.let {
//                it?.let { user ->
//                    _uiState.collect { state ->
//                        val cardId = state.allUserCards.size.plus(1).toLong()
//                        val newCard = Card(
//                            cardId = cardId,
//                            ownerId = user.userId,
//                            number = cardNumber,
//                            name = cardName
//                        )
//                        addNewCard(newCard, brand)
//                    }
//                }
//            }
//        }
    }

    fun addCardWithoutBrand(
        cardName: String,
        cardNumber: String,
        cardColor: Long
    ) {
        viewModelScope.launch {
            val user = repository.getCurrentUser().first() ?: run {
                showUserMessage("No user available")
                return@launch
            }
            val state = _uiState.value
            val cardId = state.allUserCards.size.plus(1).toLong()
            val brandId = "10$cardId".toLong()
            val newBrand = Brand(brandId, cardName, "", "", cardColor, isCustom = true)
            val newCard = Card(cardId, user.userId, cardNumber, cardName)
            addNewCard(newCard, newBrand)
        }
//        viewModelScope.launch {
//            repository.getCurrentUser().collect {
//                it?.let { user ->
//                    _uiState.collect { state ->
//                        val cardId = state.allUserCards.size.plus(1).toLong()
//                        val brandId = "10$cardId".toLong()
//                        val newBrand = Brand(
//                            brandId = brandId,
//                            name = cardName,
//                            smallLogoUrl = "",
//                            largeLogoUrl = "",
//                            accentColor = cardColor,
//                            isCustom = true
//                        )
//                        val newCard = Card(
//                            cardId = cardId,
//                            ownerId = user.userId,
//                            number = cardNumber,
//                            name = cardName
//                        )
//                        addNewCard(newCard, newBrand)
//                    }
//                }
//            }
//        }
    }

    private suspend fun addNewCard(
        card: Card,
        brand: Brand,
    ) {
        if (isSaving) return
        saveMutex.withLock {
            if (isSaving) return
            isSaving = true
            try {
                val cardResult = repository.addCard(card)
                val brandResult = repository.addBrand(brand)
                val refResult = repository.addCardBrandReference(
                    CardBrandCrossRef(card.cardId, brand.brandId)
                )
                val ok = cardResult.firstOrNull()?.let { it > 0 } == true &&
                    brandResult.firstOrNull()?.let { it > 0 } == true &&
                    refResult.firstOrNull()?.let { it > 0 } == true
                if (ok) {
                    showUserMessage("Card saved!")
                    goToTilesScreen()
                } else {
                    showUserMessage("Failed to save card!")
                }
            } finally {
                isSaving = false
            }
        }
//        viewModelScope.launch {
//            val cardWithBrand = CardWithBrand(card, brand)
//            val cardResult = repository.addCard(cardWithBrand.card)
//            val brandResult = repository.addBrand(cardWithBrand.brand)
//            val cardWithBrandResult = repository.addCardBrandReference(
//                CardBrandCrossRef(
//                    cardWithBrand.card.cardId,
//                    cardWithBrand.brand.brandId
//                )
//            )
//            val isCardResultValid = cardResult.isNotEmpty() && cardResult.first() > 0
//            val isBrandResultValid = brandResult.isNotEmpty() && brandResult.first() > 0
//            val isReferenceResultValid = cardWithBrandResult.isNotEmpty() && cardWithBrandResult.first() > 0
//            val allResultsValid = isCardResultValid && isBrandResultValid && isReferenceResultValid
//            if (allResultsValid) {
//                showUserMessage("Card saved!")
//                goToTilesScreen()
//            } else {
//                showUserMessage("Failed to save card!")
//            }
//        }
    }

    fun updateCard(currentCard: CardWithBrand, showUpdateMessage: Boolean = true) {
        viewModelScope.launch {
            val result = repository.updateCard(currentCard.card)
            if (result == 1) {
                if (_uiState.value.currentSelectedCard != null) {
                    _uiState.update { state ->
                        state.copy(
                            currentSelectedCard = currentCard
                        )
                    }
                }
                if (showUpdateMessage) {
                    showUserMessage("Card updated!")
                }
            } else {
                if (showUpdateMessage) {
                    showUserMessage("Failed to update card!")
                }
            }
        }
    }

    fun deleteCard(card: CardWithBrand) {
        viewModelScope.launch {
            val result = repository.deleteCard(card.card)
            if (result == 1) {
                _uiState.update { state ->
                    state.copy(
                        currentSelectedCard = null
                    )
                }
                showUserMessage("Card removed!")
            } else {
                showUserMessage("Failed to remove card!")
            }
        }
    }

    fun setUiStateToAddCard() {
        setToolbarTitle("Add custom card")
        setTobBarActionsForDestination(Destination.AddCardScreen)
        toggleBottomNavBarVisibility(false)
    }

    fun setUiStateToCardsList() {
        setToolbarTitle("Available Cards")
        setTobBarActionsForDestination(Destination.TilesScreen)
        toggleBottomNavBarVisibility(true)
    }

    fun setUiStateToCardDetails(topBarTitle: String) {
        setToolbarTitle(topBarTitle)
        setTobBarActionsForDestination(Destination.DetailsScreen)
        toggleBottomNavBarVisibility(false)
    }

    fun toggleFullBrightness(isFullBright: Boolean) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isFullBrightnessRequired = isFullBright
                )
            }
        }
    }

    fun showUserMessage(message: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    userMessage = message
                )
            }
        }
    }

    fun onUserMessageShown() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    userMessage = null
                )
            }
        }
    }

    fun setToolbarTitle(title: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    currentScreenTitle = title
                )
            }
        }
    }

    fun selectCard(cardWithBrand: CardWithBrand?) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(currentSelectedCard = cardWithBrand)
            }
        }
    }

    fun setTobBarActionsForDestination(destination: Destination) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    currentDestination = destination
                )
            }
        }
    }

    fun toggleBottomNavBarVisibility(isShown: Boolean) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isNavBarRequired = isShown
                )
            }
        }
    }

    fun toggleSearchIsActive(isActive: Boolean) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isSearchActive = isActive
                )
            }
        }
    }

    fun onCardSearch(query: String) {
        viewModelScope.launch {
            if (query.isNotEmpty()) {
                _uiState.update { state ->
                    println("MY_LOG --- onCardSearch -- lastSearchedQuery: $query")
                    state.copy(lastSearchedQuery = query)
                }
                val sortedList = _uiState.value.allUserCards.filter { (card, brand) ->
                    card.number.contains(
                        query,
                        true
                    )
                        || brand.name.contains(
                        query,
                        true
                    )
                }
                println("MY_LOG --- sortedList size: ${sortedList.size}")
                _uiState.update { state ->
                    state.copy(allCardsFiltered = sortedList)
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        allCardsFiltered = state.allUserCards,
                        lastSearchedQuery = null
                    )
                }
            }
        }
    }

    fun goToCarouselScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.CarouselScreen)
        }
    }

    fun goToTilesScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.TilesScreen)
        }
    }

    fun closeDetailsScreen() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    currentSelectedCard = null,
                    lastNavIndex = 1
                )
            }
        }
    }

    fun goToSettingsScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.SettingsScreen)
        }
    }

    fun goToAddCardScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.AddCardScreen)
            _uiState.update { state ->
                state.copy(
                    lastNavIndex = 1
                )
            }
        }
    }

    fun goBack() {
        viewModelScope.launch {
            navigator.navigateUp()
        }
    }

    fun onResume() {
        rotationManager.register()
        collectDataFromSensorManager()
    }

    fun onPause() {
        rotationManager.unregister()
    }

    private fun collectDataFromSensorManager() {
        if (rotationManager.isAvailable) {
            viewModelScope.launch {
                rotationManager.rotationData.collectLatest { data ->
                    _rotationDataState.update { currentState ->
                        currentState.copy(rotationData = data)
                    }
                }
            }
        }
    }

    private fun getCardsData() {
        viewModelScope.launch {
            try {
                _uiState.update { state ->
                    state.copy(isLoadingData = true)
                }
                repository.getCardsWithBrandsForActiveUser().collect { user ->
                    user?.cards?.let { cards ->
                        _uiState.update { state ->
                            state.copy(
                                isLoadingData = false,
                                allUserCards = cards,
                                favoriteCards = cards.filter { it.card.isFavorite }
                                    .sortedByDescending({ it.card.isFavorite })
                            )
                        }
                    } ?: run {
                        retryLoadingCardData()
                    }
                }
            } catch (e: IllegalStateException) {
                retryLoadingCardData(e)
            }
        }
    }

    fun getAllBrands() {
        viewModelScope.launch {
            repository.getAllBrands().collect { brands ->
                _uiState.update { state ->
                    state.copy(
                        allBrands = brands
                    )
                }
            }
        }
    }

    fun updateSaveButtonState(showSaveButton: Boolean) {
        viewModelScope.launch {
            repository.getAllBrands().collect { brands ->
                _uiState.update { state ->
                    state.copy(
                        isSaveCardActionRequired = showSaveButton
                    )
                }
            }
        }
    }

    private fun retryLoadingCardData(e: IllegalStateException? = null) {
        var tries = 3
        viewModelScope.launch {
            if (tries > 0) {
                dataInitializer.initMockData()
                getCardsData()
                tries--
            } else {
                _uiState.update { state ->
                    state.copy(isLoadingData = false)
                }
                e?.let {
                    println("IllegalStateException: Error initializing mock data: ${it.message}")
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        dataInitializer.clear()
    }
}
