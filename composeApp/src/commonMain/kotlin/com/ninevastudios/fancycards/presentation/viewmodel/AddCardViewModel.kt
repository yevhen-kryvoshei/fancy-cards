package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ninevastudios.fancycards.data.Brand
import com.ninevastudios.fancycards.presentation.state.AddCardState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddCardViewModel() : ViewModel() {

    private val _uiState = MutableStateFlow(AddCardState())
    val uiState = _uiState.asStateFlow()

    fun setNeedToScanCard(isNeedToScan: Boolean) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(isNeedToScanCard = isNeedToScan)
            }
        }
    }

    fun setCurrentCardName(name: String?) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(currentCardName = name)
            }
        }
    }

    fun setCurrentCardNumber(number: String?) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(currentCardNumber = number)
            }
        }
    }

    fun setCurrentCardBrand(brand: Brand?) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(currentCardBrand = brand)
            }
        }
    }

    fun setCurrentCardColor(color: Int?) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(currentCardColor = color)
            }
        }
    }

    fun setCurrentPage(pageIndex: Int) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(currentSelectedPage = pageIndex)
            }
        }
    }

    fun setCardBrandAsCustom(isCustom: Boolean) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(isCustomBrand = isCustom)
            }
        }
    }

    fun resetCurrentData() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    currentCardName = null,
                    currentCardNumber = null,
                    currentCardBrand = null,
                    currentCardColor = null
                )
            }
        }
    }
}
