package com.example.p7.data.lokal

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.p7.db.DatabaseResep
import java.io.File
import java.util.Properties

actual class DriverFactory(private val berkas: File? = File(System.getProperty("user.home"), ".resep-anak-kos/resep.db")) {
    actual fun buatDriver(): SqlDriver {
        if (berkas == null) {
            return JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties(), DatabaseResep.Schema)
        }
        berkas.parentFile?.mkdirs()
        return JdbcSqliteDriver("jdbc:sqlite:${berkas.absolutePath}", Properties(), DatabaseResep.Schema)
    }
}
