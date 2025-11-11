package com.ninevastudios.fancycards.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.ninevastudios.fancycards.data.FancyCardsDB
import com.ninevastudios.fancycards.data.getDataStore
import com.ninevastudios.fancycards.data.getDatabase
import com.ninevastudios.fancycards.domain.RotationSensorManager
import com.ninevastudios.fancycards.domain.ScreenUtils
import org.koin.dsl.module

/**
 * Koin DI module for objects that requires iOS specific initialization.
 */
actual val platformModule = module {
    single<FancyCardsDB> { getDatabase() }
    single<DataStore<Preferences>> { getDataStore() }
    single<RotationSensorManager> { RotationSensorManager() }
    single<ScreenUtils> { ScreenUtils() }
}
