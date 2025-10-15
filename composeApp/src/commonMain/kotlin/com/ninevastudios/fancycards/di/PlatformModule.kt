package com.ninevastudios.fancycards.di

import org.koin.core.module.Module

/**
 * Koin DI module for objects that requires platform specific initialization.
 */
expect val platformModule: Module
