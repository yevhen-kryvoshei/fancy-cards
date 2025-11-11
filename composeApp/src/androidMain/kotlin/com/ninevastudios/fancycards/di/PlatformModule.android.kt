package com.ninevastudios.fancycards.di

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.ninevastudios.fancycards.MainActivity
import com.ninevastudios.fancycards.data.FancyCardsDB
import com.ninevastudios.fancycards.data.getDataStore
import com.ninevastudios.fancycards.data.getDatabase
import com.ninevastudios.fancycards.domain.RotationSensorManager
import com.ninevastudios.fancycards.domain.ScreenUtils
import org.koin.dsl.module

/**
 * Koin DI module for objects that requires android specific initialization.
 */
@RequiresApi(Build.VERSION_CODES.O)
actual val platformModule = module {
    single<FancyCardsDB> { getDatabase(get()) }
    single<DataStore<Preferences>> { getDataStore(get()) }
    single<RotationSensorManager> { RotationSensorManager(get()) }
    single<ScreenUtils> { ScreenUtils(get()) }
}
