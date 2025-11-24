package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavOptionsBuilder
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.data.DataInitializer
import com.ninevastudios.fancycards.data.FancyCardsRepository
import com.ninevastudios.fancycards.domain.RotationSensorManager
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.NavigationAction
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.state.MainScreenState
import com.ninevastudios.fancycards.presentation.state.SensorDataState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

    init {
        getCardsData()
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
        println("MY_LOG --- setUiStateToAddCard AddCardScreen")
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
        println("MY_LOG --- setTobBarActionsForDestination")
        println("MY_LOG --- destination: $destination")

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

    fun onCardSearch(query: String) {
        println("MY_LOG --- onCardSearch: $query")
        viewModelScope.launch {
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
                    state.copy(allCardsFiltered = emptyList())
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
        val navigationAction = NavigationAction.Navigate(
            destination = Destination.AddCardScreen,
        )
        viewModelScope.launch {
            navigator.navigate(Destination.AddCardScreen)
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
