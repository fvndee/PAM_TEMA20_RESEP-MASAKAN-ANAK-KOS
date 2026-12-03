package com.example.p10

class JVMPlatform: Platform {
    override val name: String = "Desktop (Java ${System.getProperty("java.version")})"
}

actual fun getPlatform(): Platform = JVMPlatform()
actual val alamatServer: String = "http://localhost:8080"
