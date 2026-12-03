package com.example.p8.data.lokal

import app.cash.sqldelight.db.SqlDriver
import com.example.p8.db.DatabaseResep

expect class DriverFactory {
    fun buatDriver(): SqlDriver
}

fun buatDatabase(pabrik: DriverFactory): DatabaseResep = DatabaseResep(pabrik.buatDriver())
