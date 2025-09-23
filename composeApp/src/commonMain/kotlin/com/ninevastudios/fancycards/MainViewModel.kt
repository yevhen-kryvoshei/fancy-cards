package com.ninevastudios.fancycards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.navigation.Destination
import com.ninevastudios.fancycards.navigation.Navigator
import kotlinx.coroutines.launch

class MainViewModel(
    private val navigator: Navigator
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
