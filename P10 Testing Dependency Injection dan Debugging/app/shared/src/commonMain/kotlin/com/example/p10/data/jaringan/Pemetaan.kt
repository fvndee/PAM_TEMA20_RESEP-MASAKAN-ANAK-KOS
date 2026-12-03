package com.example.p10.data.jaringan

import com.example.p10.dto.KategoriDto
import com.example.p10.dto.ResepDto
import com.example.p10.model.KategoriResep
import com.example.p10.model.Resep
import com.example.p10.model.StatusResep
import com.example.p10.model.label

fun KategoriDto.keKategori() = KategoriResep(id, nama, deskripsi)

fun teksKeStatus(teks: String): StatusResep = when (teks) {
    "Disetujui" -> StatusResep.Disetujui
    "Ditolak" -> StatusResep.Ditolak
    else -> StatusResep.Diajukan
}

fun ResepDto.keResep() = Resep(
    id = id,
    nama = nama,
    deskripsi = deskripsi,
    bahan = bahan,
    langkah = langkah,
    waktuMasakMenit = waktuMasakMenit,
    estimasiBiaya = estimasiBiaya,
    porsi = porsi,
    alatMasak = alatMasak,
    kategori = kategori.keKategori(),
    status = teksKeStatus(status),
    fotoUrl = fotoUrl
)

fun StatusResep.keTeks(): String = label()
