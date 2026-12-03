package com.example.p7

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect val alamatServer: String
