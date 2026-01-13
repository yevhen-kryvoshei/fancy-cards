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
import com.ninevastudios.fancycards.presentation.state.MainScreenEvents
import com.ninevastudios.fancycards.presentation.state.MainScreenState
import com.ninevastudios.fancycards.presentation.state.SensorDataState
import com.ninevastudios.fancycards.presentation.state.TextMessage
import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.label_add_custom_card
import fancycards.composeapp.generated.resources.label_available_cards
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

class MainViewModel(
    private val navigator: Navigator,
    private val repository: FancyCardsRepository,
    private val rotationManager: RotationSensorManager,
    private val dataInitializer: DataInitializer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainScreenState())
    val uiState = _uiState
        .onStart { loadData() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = MainScreenState()
        )

    private val _events = MutableSharedFlow<MainScreenEvents>(replay = 1, extraBufferCapacity = 2)
    val events = _events.asSharedFlow()

    private val _rotationDataState = MutableStateFlow(SensorDataState())
    val rotationDataState = _rotationDataState.asStateFlow()

    private val saveMutex = Mutex()
    private var isSaving = false

    private fun loadData() {
        getCardsData()
        getAllBrands()
        dataInitializer.initData()
    }

    fun addCardWithExistingBrand(
        cardName: String?,
        cardNumber: String?,
        brand: Brand?
    ) {
        viewModelScope.launch {
            val user = repository.getCurrentUser().first()
            when {
                user == null -> {
                    sendEvent(TextMessage.ERROR_NO_USER_AVAILABLE)
                }

                cardNumber == null -> {
                    sendEvent(TextMessage.ERROR_NO_CARD_NUMBER)
                }

                cardName == null -> {
                    sendEvent(TextMessage.ERROR_NO_CARD_NAME)
                }

                brand == null -> {
                    sendEvent(TextMessage.ERROR_NO_CARD_STYLE)
                }

                else -> {
                    val state = _uiState.value
                    val cardId = state.allUserCards.size.plus(1).toLong()
                    val newCard = Card(cardId, user.userId, cardNumber, cardName)
                    addNewCard(newCard, brand)
                }
            }
        }
    }

    fun addCardWithoutBrand(
        cardName: String?,
        cardNumber: String?,
        cardColor: Int?
    ) {
        viewModelScope.launch {
            val user = repository.getCurrentUser().first()
            when {
                user == null -> {
                    sendEvent(TextMessage.ERROR_NO_USER_AVAILABLE)
                }

                cardNumber == null -> {
                    sendEvent(TextMessage.ERROR_NO_CARD_NUMBER)
                }

                cardName == null -> {
                    sendEvent(TextMessage.ERROR_NO_CARD_NAME)
                }

                cardColor == null -> {
                    sendEvent(TextMessage.ERROR_NO_CARD_STYLE)
                }

                else -> {
                    val state = _uiState.value
                    val cardId = state.allUserCards.size.plus(1).toLong()
                    val brandId = "1000$cardId"
                    val newBrand = Brand(
                        brandId = brandId,
                        name = cardName,
                        accentColor = cardColor,
                        logoReference = "",
                        isCustom = true
                    )
                    val newCard = Card(cardId, user.userId, cardNumber, cardName)
                    addNewCard(newCard, newBrand)
                }
            }
        }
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
                    sendEvent(TextMessage.MESSAGE_CARD_SAVED)
                    goToTilesScreen()
                } else {
                    sendEvent(TextMessage.ERROR_CARD_SAVE_FAIL)
                }
            } finally {
                isSaving = false
            }
        }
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
                    sendEvent(TextMessage.MESSAGE_CARD_UPDATED)
                }
            } else {
                if (showUpdateMessage) {
                    sendEvent(TextMessage.ERROR_CARD_UPDATE_FAIL)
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
                sendEvent(TextMessage.MESSAGE_CARD_REMOVED)
            } else {
                sendEvent(TextMessage.ERROR_CARD_REMOVE_FAIL)
            }
        }
    }

    fun setUiStateToBrandSelection() {
        setToolbarTitle(Res.string.label_add_custom_card)
        setTobBarActionsForDestination(Destination.Screen.BrandSelection)
        toggleBottomNavBarVisibility(false)

    }

    fun setUiStateToScanCard() {
        setToolbarTitle(null)
        setTobBarActionsForDestination(Destination.Screen.ScanCard)
        toggleBottomNavBarVisibility(false)
    }

    fun setUiStateToCardConfirmation() {
        setToolbarTitle(Res.string.label_add_custom_card)
        setTobBarActionsForDestination(Destination.Screen.CardConfirmation)
        toggleBottomNavBarVisibility(false)
    }

    fun setUiStateToCardsList() {
        setToolbarTitle(Res.string.label_available_cards)
        setTobBarActionsForDestination(Destination.Screen.Tiles)
        toggleBottomNavBarVisibility(true)
    }

    fun setUiStateToCardDetails(topBarTitle: String) {
        setToolbarTitle(topBarTitle)
        setTobBarActionsForDestination(Destination.Screen.Details)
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

    fun sendEvent(event: MainScreenEvents) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    fun setToolbarTitle(titleRes: StringResource) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    currentScreenTitle = getString(titleRes)
                )
            }
        }
    }

    fun setToolbarTitle(title: String?) {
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

    fun onSearch(query: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(lastSearchedQuery = query)
            }
            when (_uiState.value.currentDestination) {
                Destination.Screen.Tiles -> {
                    if (query.isNotEmpty()) {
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

                Destination.Screen.BrandSelection -> {
                    if (query.isNotEmpty()) {
                        val sortedList = _uiState.value.allBrands.filter { brand ->
                            brand.name.contains(
                                query,
                                true
                            )
                        }
                        _uiState.update { state ->
                            state.copy(allBrandsFiltered = sortedList)
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                allBrandsFiltered = state.allBrands,
                                lastSearchedQuery = null
                            )
                        }
                    }
                }

                else -> {}
            }
        }
    }

    fun goToCarouselScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.Screen.Carousel)
        }
    }

    fun goToTilesScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.Screen.Tiles)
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

    fun goToAddCardScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.Route.AddCard)
            _uiState.update { state ->
                state.copy(
                    isSearchActive = false,
                    lastNavIndex = 1
                )
            }
        }
    }

    fun goToScanCardScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.Screen.ScanCard)
        }
    }

    fun goToCardConfirmationScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.Screen.CardConfirmation)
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

    private fun retryLoadingCardData(e: IllegalStateException? = null) {
        var tries = 3
        viewModelScope.launch {
            if (tries > 0) {
                dataInitializer.initData()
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
