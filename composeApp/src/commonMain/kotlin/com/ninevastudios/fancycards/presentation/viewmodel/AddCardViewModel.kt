package com.ninevastudios.fancycards.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.ninevastudios.fancycards.presentation.state.AddCardState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AddCardViewModel() : ViewModel() {

    private val _uiState = MutableStateFlow(AddCardState())
    val uiState = _uiState.asStateFlow()
}
