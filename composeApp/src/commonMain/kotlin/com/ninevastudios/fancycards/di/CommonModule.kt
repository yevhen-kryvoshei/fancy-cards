package com.ninevastudios.fancycards.di

import com.ninevastudios.fancycards.data.FancyCardsDB
import com.ninevastudios.fancycards.data.FancyCardsDao
import com.ninevastudios.fancycards.presentation.navigation.DefaultNavigator
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Koin DI module for objects that do not requires platform specific initialization.
 */
val commonModule = module {
    single<FancyCardsDao> { get<FancyCardsDB>().getDao() }
    single<Navigator> {
        DefaultNavigator(startDestination = Destination.MainGraph)
    }
    viewModelOf(::MainViewModel)
}
