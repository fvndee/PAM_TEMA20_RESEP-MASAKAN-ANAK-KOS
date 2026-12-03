package com.example.p7

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.p7.data.lokal.DriverFactory

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Resep Anak Kos",
    ) {
        App(DriverFactory())
    }
}