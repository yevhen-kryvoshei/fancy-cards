package com.ninevastudios.fancycards.di

import com.ninevastudios.fancycards.data.DataInitializer
import com.ninevastudios.fancycards.data.FancyCardsDB
import com.ninevastudios.fancycards.data.FancyCardsDao
import com.ninevastudios.fancycards.data.FancyCardsRepository
import com.ninevastudios.fancycards.data.FancyCardsRepositoryImpl
import com.ninevastudios.fancycards.presentation.navigation.DefaultNavigator
import com.ninevastudios.fancycards.presentation.navigation.Destination
import com.ninevastudios.fancycards.presentation.navigation.Navigator
import com.ninevastudios.fancycards.presentation.viewmodel.AddCardViewModel
import com.ninevastudios.fancycards.presentation.viewmodel.MainViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Koin DI module for objects that do not requires platform specific initialization.
 */
val commonModule = module {
    single<Navigator> {
        DefaultNavigator(startDestination = Destination.Route.Main)
    }
    single<FancyCardsDao> { get<FancyCardsDB>().getDao() }
    single<FancyCardsRepository> { FancyCardsRepositoryImpl(get(), get()) }
    single<DataInitializer> { DataInitializer(get(), get()) }
    viewModelOf(::MainViewModel)
    viewModelOf(::AddCardViewModel)
}
