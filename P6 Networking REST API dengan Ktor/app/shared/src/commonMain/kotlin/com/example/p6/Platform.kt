package com.example.p6

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform