package com.example.p10.data.lokal

import com.example.p10.data.daftarKategori
import com.example.p10.db.DatabaseResep
import com.example.p10.ui.FormResepUiState

class DrafResep(db: DatabaseResep) {
    private val query = db.drafQueries

    fun ambil(): FormResepUiState? = query.ambilDraf().executeAsOneOrNull()?.let { draf ->
        FormResepUiState(
            nama = draf.nama,
            deskripsi = draf.deskripsi,
            bahan = draf.bahan,
            langkah = draf.langkah,
            waktuMasak = draf.waktuMasak,
            estimasiBiaya = draf.estimasiBiaya,
            porsi = draf.porsi,
            alatMasak = draf.alatMasak,
            kategori = daftarKategori.find { it.id.toLong() == draf.kategoriId } ?: daftarKategori.first()
        )
    }

    fun simpan(isian: FormResepUiState) = query.simpanDraf(
        isian.nama,
        isian.deskripsi,
        isian.bahan,
        isian.langkah,
        isian.waktuMasak,
        isian.estimasiBiaya,
        isian.porsi,
        isian.alatMasak,
        isian.kategori.id.toLong()
    )

    fun hapus() = query.hapusDraf()
}
