package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import kotlinx.coroutines.launch

class MainViewModel(
    private val navigator: Navigator,
    private val repository: FancyCardsRepository,
): ViewModel() {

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
}
