package com.ninevastudios.fancycards.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.ninevastudios.fancycards.data.FancyCardsDB
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module

/**
 * Koin DI module for objects that requires android specific initialization.
 */
actual val platformModule = module {
    single<FancyCardsDB> { getFancyCardsDatabase(get()) }
}

fun getFancyCardsDatabase(context: Context): FancyCardsDB {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("fancy_cards.db")
    return Room
        .databaseBuilder<FancyCardsDB>(
            context = appContext,
            name = dbFile.absolutePath
        )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
