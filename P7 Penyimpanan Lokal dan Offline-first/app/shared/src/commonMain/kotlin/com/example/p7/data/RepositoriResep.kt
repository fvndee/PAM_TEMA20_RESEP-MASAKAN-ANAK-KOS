package com.example.p7.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.example.p7.data.jaringan.SumberResep
import com.example.p7.data.jaringan.keTeks
import com.example.p7.data.lokal.keEntity
import com.example.p7.data.lokal.keResep
import com.example.p7.db.DatabaseResep
import com.example.p7.dto.ResepBaruDto
import com.example.p7.model.Resep
import com.example.p7.model.StatusResep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RepositoriResep(
    private val sumber: SumberResep,
    private val db: DatabaseResep
) {
    private val query = db.resepQueries

    fun pantauSemua(): Flow<List<Resep>> =
        query.semua().asFlow().mapToList(Dispatchers.Default).map { daftar -> daftar.map { it.keResep() } }

    fun pantauSatu(id: Int): Flow<Resep?> =
        query.byId(id.toLong()).asFlow().mapToOneOrNull(Dispatchers.Default).map { it?.keResep() }

    suspend fun segarkan() {
        val baru = sumber.ambilSemua()
        db.transaction {
            query.hapusSemua()
            baru.forEach { query.simpan(it.keEntity()) }
        }
    }

    suspend fun tambah(baru: ResepBaruDto): Int {
        val tersimpan = sumber.tambah(baru)
        query.simpan(tersimpan.keEntity())
        return tersimpan.id
    }

    suspend fun ubahStatus(id: Int, status: StatusResep) {
        val hasil = sumber.ubahStatus(id, status.keTeks())
        query.simpan(hasil.keEntity())
    }
}
