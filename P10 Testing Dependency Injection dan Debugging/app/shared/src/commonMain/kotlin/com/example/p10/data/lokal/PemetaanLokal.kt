package com.example.p10.data.lokal

import com.example.p10.data.jaringan.teksKeStatus
import com.example.p10.db.ResepEntity
import com.example.p10.dto.ResepDto
import com.example.p10.model.KategoriResep
import com.example.p10.model.Resep

fun ResepDto.keEntity() = ResepEntity(
    id = id.toLong(),
    nama = nama,
    deskripsi = deskripsi,
    bahan = bahan.joinToString("\n"),
    langkah = langkah.joinToString("\n"),
    waktuMasakMenit = waktuMasakMenit.toLong(),
    estimasiBiaya = estimasiBiaya.toLong(),
    porsi = porsi.toLong(),
    alatMasak = alatMasak,
    kategoriId = kategori.id.toLong(),
    kategoriNama = kategori.nama,
    kategoriDeskripsi = kategori.deskripsi,
    status = status,
    fotoUrl = fotoUrl
)

fun ResepEntity.keResep() = Resep(
    id = id.toInt(),
    nama = nama,
    deskripsi = deskripsi,
    bahan = bahan.lines().filter { it.isNotBlank() },
    langkah = langkah.lines().filter { it.isNotBlank() },
    waktuMasakMenit = waktuMasakMenit.toInt(),
    estimasiBiaya = estimasiBiaya.toInt(),
    porsi = porsi.toInt(),
    alatMasak = alatMasak,
    kategori = KategoriResep(kategoriId.toInt(), kategoriNama, kategoriDeskripsi),
    status = teksKeStatus(status),
    fotoUrl = fotoUrl
)
