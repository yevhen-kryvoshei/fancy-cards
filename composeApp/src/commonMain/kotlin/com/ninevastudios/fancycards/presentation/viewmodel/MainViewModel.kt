package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.data.DataInitializer
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import kotlinx.coroutines.launch

class MainViewModel(
    private val navigator: Navigator,
    private val repository: FancyCardsRepository,
    dataInitializer: DataInitializer
): ViewModel() {

    init {
        dataInitializer.init()
    }

    fun goToDetailScreen(selectedCardId: Long) {
        viewModelScope.launch {
            navigator.navigate(
                destination = Destination.DetailScreen(selectedCardId),
            )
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
                println("MY_LOG --- getDefaultUserCards --- user with card : $it")
            }
        }
    }
}
