package com.example.p8

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect val alamatServer: String
