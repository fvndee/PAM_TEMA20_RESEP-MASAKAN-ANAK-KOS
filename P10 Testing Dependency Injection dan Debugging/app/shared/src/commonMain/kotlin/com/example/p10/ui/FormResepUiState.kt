package com.example.p10.ui

import com.example.p10.data.daftarKategori
import com.example.p10.dto.ResepBaruDto
import com.example.p10.model.KategoriResep

data class FormResepUiState(
    val nama: String = "",
    val deskripsi: String = "",
    val bahan: String = "",
    val langkah: String = "",
    val waktuMasak: String = "",
    val estimasiBiaya: String = "",
    val porsi: String = "1",
    val alatMasak: String = "",
    val kategori: KategoriResep = daftarKategori.first(),
    val sedangMenyimpan: Boolean = false,
    val pesan: String? = null,
    val idTersimpan: Int? = null
) {
    val daftarBahan: List<String>
        get() = bahan.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val daftarLangkah: List<String>
        get() = langkah.lines().map { it.trim() }.filter { it.isNotEmpty() }

    val namaTerlaluPendek: Boolean
        get() = nama.isNotEmpty() && nama.trim().length < 3

    val bisaSimpan: Boolean
        get() = nama.trim().length >= 3 &&
            deskripsi.isNotBlank() &&
            daftarBahan.isNotEmpty() &&
            daftarLangkah.isNotEmpty() &&
            (waktuMasak.toIntOrNull() ?: 0) > 0 &&
            (estimasiBiaya.toIntOrNull() ?: 0) > 0 &&
            (porsi.toIntOrNull() ?: 0) > 0 &&
            alatMasak.isNotBlank() &&
            !sedangMenyimpan
}

fun FormResepUiState.keResepBaru() = ResepBaruDto(
    nama = nama.trim(),
    deskripsi = deskripsi.trim(),
    bahan = daftarBahan,
    langkah = daftarLangkah,
    waktuMasakMenit = waktuMasak.toInt(),
    estimasiBiaya = estimasiBiaya.toInt(),
    porsi = porsi.toInt(),
    alatMasak = alatMasak.trim(),
    kategoriId = kategori.id
)
