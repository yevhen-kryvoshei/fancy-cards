package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.data.DataInitializer
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import com.ninevastudios.fancycards.domain.RotationSensorManager
import com.ninevastudios.fancycards.domain.ScreenUtils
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
    private val dataInitializer: DataInitializer,
    private val screenUtils: ScreenUtils
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainScreenState())
    val uiState = _uiState.asStateFlow()

    private val _rotationDataState = MutableStateFlow(SensorDataState())
    val rotationDataState = _rotationDataState.asStateFlow()

    init {
        getCardsData()
    }

    fun setCardFavoriteState(cardId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.updateCardFavoriteState(cardId, isFavorite)
        }
    }

    fun setToolbarTitles(title: String, subTitle: String? = null) {
        _uiState.update { state ->
            state.copy(
                currentScreenTitle = title,
                currentScreenSubtitle = subTitle
            )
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

    fun setBrightnessToMax() {
        screenUtils.setMaxScreenBrightness()
    }

    fun setBrightnessToNormal() {
        screenUtils.setNormalBrightness()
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
