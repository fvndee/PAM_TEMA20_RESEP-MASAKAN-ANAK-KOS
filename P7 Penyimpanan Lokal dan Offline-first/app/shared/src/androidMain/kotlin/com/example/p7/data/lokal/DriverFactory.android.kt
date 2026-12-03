package com.example.p7.data.lokal

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.p7.db.DatabaseResep

actual class DriverFactory(private val context: Context) {
    actual fun buatDriver(): SqlDriver = AndroidSqliteDriver(DatabaseResep.Schema, context, "resep.db")
}
