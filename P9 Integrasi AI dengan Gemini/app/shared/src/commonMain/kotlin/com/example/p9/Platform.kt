package com.example.p9

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect val alamatServer: String
