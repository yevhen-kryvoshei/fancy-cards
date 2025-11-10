package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.data.CardWithBrand
import com.ninevastudios.fancycards.data.DataInitializer
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import com.ninevastudios.fancycards.domain.RotationSensorManager
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.screen.carousel.state.MainScreenState
import com.ninevastudios.fancycards.presentation.screen.carousel.state.SensorDataState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val navigator: Navigator,
    private val repository: FancyCardsRepository,
    private val rotationManager: RotationSensorManager,
    dataInitializer: DataInitializer
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainScreenState())
    val uiState = _uiState.asStateFlow()

    private val _rotationDataState = MutableStateFlow(SensorDataState())
    val rotationDataState = _rotationDataState.asStateFlow()

    init {
        dataInitializer.init()
        getCardsData()
    }

    fun setCardFavoriteState(cardId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            //TODO check why favorite state not surviving app recreation
            val updateState = repository.updateCardFavoriteState(cardId, isFavorite)
            if (updateState == 1) {
                getCardsData()
            } else {
                //TODO show update error message
            }
        }
    }

    fun onCardSelected(card: CardWithBrand) {
        viewModelScope.launch {
//            _uiState.emit(
//                _uiState.value.copy(
//                    currentScreenTitle = card.brand.name,
//                    currentScreenSubtitle = card.card.number
//                )
//            )
            _uiState.update { state ->
                state.copy(
                    currentScreenTitle = card.brand.name,
                    currentScreenSubtitle = card.card.number
                )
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

    fun goBack() {
        viewModelScope.launch {
            navigator.navigateUp()
        }
    }

    fun getDefaultUserCards() {
        viewModelScope.launch {
            repository.getCardsWithBrandsForActiveUser().collect {
                _uiState.emit(
                    _uiState.value.copy(
                        allUserCards = it?.cards ?: emptyList()
                    )
                )
            }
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
                    _uiState.emit(
                        _uiState.value.copy(
                            allUserCards = cards,
                            favoriteCards = cards.filter { it.card.isFavorite }
                        )
                    )
                }
            }
        }
    }
}
