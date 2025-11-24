package com.ninevastudios.fancycards.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class SettingsState {
    internal var isSettingsOpen by mutableStateOf(false)
        private set

    fun open() {
        isSettingsOpen = true
    }

    fun close() {
        isSettingsOpen = false
    }
}

@Composable
internal expect fun SettingsController(state: SettingsState)

@Composable
fun rememberSettingsController(): SettingsState {
    val state = remember { SettingsState() }
    SettingsController(state)
    return state
}
