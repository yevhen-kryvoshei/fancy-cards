package com.ninevastudios.fancycards

import android.app.Application
import com.ninevastudios.fancycards.di.commonModule
import com.ninevastudios.fancycards.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainApplication: Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MainApplication)
            modules(commonModule, platformModule)
        }
    }
}
