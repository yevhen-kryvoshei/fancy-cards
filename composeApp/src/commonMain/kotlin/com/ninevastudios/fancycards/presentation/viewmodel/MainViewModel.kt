package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.data.DataInitializer
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import com.ninevastudios.fancycards.domain.RotationSensorManager
import com.ninevastudios.fancycards.presentation.navigation.Destination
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

    fun updateCard(currentCard: CardWithBrand) {
        viewModelScope.launch {
            val result = repository.updateCard(currentCard.card)
            println("MY_LOG --- updateCard state: $result")

            if (result == 1) {
                _uiState.update { state ->
                    state.copy(
                        currentSelectedCard = currentCard
                    )
                }
            }
        }
    }

    fun deleteCard(card: CardWithBrand) {
        viewModelScope.launch {
            val result = repository.deleteCard(card.card)
            println("MY_LOG --- deleteCard state: $result")
            if (result == 1) {
                _uiState.update { state ->
                    state.copy(
                        currentSelectedCard = null
                    )
                }
            }
        }
    }

    fun setToolbarTitle(title: String) {
        _uiState.update { state ->
            state.copy(
                currentScreenTitle = title
            )
        }
    }

    fun selectCard(cardWithBrand: CardWithBrand) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(currentSelectedCard = cardWithBrand)
            }
        }
    }

    fun setTobBarActionsForDestination(
        destination: Destination,
        currentCard: CardWithBrand? = null
    ) {
        println("MY_LOG --- setTobBarActionsForDestination")
        println("MY_LOG --- currentCard: $currentCard")
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    currentDestination = destination,
                    currentSelectedCard = currentCard
                )
            }
        }
    }

    fun onCardSearch(query: String) {
        viewModelScope.launch {
            if (query.isNotEmpty()) {
                val sortedList = _uiState.value.allUserCards.filter { (card, brand) ->
                    card.number.contains(query) || brand.name.contains(query)
                }
                _uiState.update { state ->
                    state.copy(allUserCards = sortedList)
                }
            } else {
                getCardsData()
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

    fun goToSettingsScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.SettingsScreen)
        }
    }

    fun goToAddCardScreen() {
        viewModelScope.launch {
            navigator.navigate(Destination.SettingsScreen)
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
            repository.getCardsWithBrandsForActiveUser().collect { user ->
                user?.cards?.let { cards ->
                    _uiState.update { state ->
                        state.copy(
                            allUserCards = cards,
                            favoriteCards = cards.filter { it.card.isFavorite }
                                .sortedByDescending({ it.card.isFavorite })
                        )
                    }
                } ?: run {
                    dataInitializer.initMockdata()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        dataInitializer.clear()
    }
}
