package com.ninevastudios.fancycards

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform