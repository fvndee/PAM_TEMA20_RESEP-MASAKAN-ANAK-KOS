package com.example.p10.data.lokal

import app.cash.sqldelight.db.SqlDriver
import com.example.p10.db.DatabaseResep

expect class DriverFactory {
    fun buatDriver(): SqlDriver
}

fun buatDatabase(pabrik: DriverFactory): DatabaseResep = DatabaseResep(pabrik.buatDriver())
