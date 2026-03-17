package org.example.iosbug

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform