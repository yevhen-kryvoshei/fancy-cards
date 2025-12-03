package com.ninevastudios.fancycards

import com.ninevastudios.fancycards.di.commonModule
import com.ninevastudios.fancycards.di.platformModule
import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        modules(commonModule, platformModule)
    }
}
