package com.ninevastudios.fancycards.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.ninevastudios.fancycards.data.FancyCardsDB
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * Koin DI module for objects that requires iOS specific initialization.
 */
actual val platformModule = module{
    single<FancyCardsDB> { getFancyCardsDatabase() }
}

fun getFancyCardsDatabase(): FancyCardsDB {
    val dbFilePath = documentDirectory() + "/fancy_cards.db"
    return Room
        .databaseBuilder<FancyCardsDB>(
            name = dbFilePath
        )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null
    )
    return requireNotNull(documentDirectory?.path)
}
