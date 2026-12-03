package com.example.p8

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.p8.data.lokal.DriverFactory

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Resep Anak Kos",
    ) {
        App(DriverFactory())
    }
}