package com.example.p10.dto

import kotlinx.serialization.Serializable

@Serializable
data class KategoriDto(
    val id: Int,
    val nama: String,
    val deskripsi: String
)

@Serializable
data class ResepDto(
    val id: Int,
    val nama: String,
    val deskripsi: String,
    val bahan: List<String>,
    val langkah: List<String>,
    val waktuMasakMenit: Int,
    val estimasiBiaya: Int,
    val porsi: Int,
    val alatMasak: String,
    val kategori: KategoriDto,
    val status: String,
    val fotoUrl: String? = null
)

@Serializable
data class ResepBaruDto(
    val nama: String,
    val deskripsi: String,
    val bahan: List<String>,
    val langkah: List<String>,
    val waktuMasakMenit: Int,
    val estimasiBiaya: Int,
    val porsi: Int,
    val alatMasak: String,
    val kategoriId: Int
)

@Serializable
data class UbahStatusDto(val status: String)
