package com.ninevastudios.fancycards

import com.ninevastudios.fancycards.di.appModule
import org.koin.core.context.startKoin

fun initKoin(){
    startKoin {
        modules(appModule, dbModule)
    }
}
