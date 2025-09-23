package com.ninevastudios.fancycards.di

import com.ninevastudios.fancycards.MainViewModel
import com.ninevastudios.fancycards.navigation.DefaultNavigator
import com.ninevastudios.fancycards.navigation.Destination
import com.ninevastudios.fancycards.navigation.Navigator
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<Navigator> {
        DefaultNavigator(startDestination = Destination.MainGraph)
    }
    viewModelOf(::MainViewModel)
}