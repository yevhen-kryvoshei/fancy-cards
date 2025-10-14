package com.ninevastudios.fancycards.di

import com.ninevastudios.fancycards.presentation.navigation.DefaultNavigator
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<Navigator> {
        DefaultNavigator(startDestination = Destination.MainGraph)
    }
    viewModelOf(::MainViewModel)
}
