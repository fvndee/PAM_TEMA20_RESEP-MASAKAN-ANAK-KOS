package com.example.p10

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect val alamatServer: String
