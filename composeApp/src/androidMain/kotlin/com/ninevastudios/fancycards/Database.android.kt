package com.ninevastudios.fancycards

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.ninevastudios.fancycards.data.FancyCardsDB
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module

actual val dbModule = module {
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
