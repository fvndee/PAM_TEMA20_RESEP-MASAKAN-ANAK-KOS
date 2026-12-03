package com.example.p10.ai

import kotlinx.serialization.Serializable

@Serializable
data class SaranResep(
    val nama: String,
    val bahan: List<String>,
    val langkah: List<String>,
    val perkiraanBiaya: Int,
    val lamaMasakMenit: Int
)

@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val items: Skema? = null,
    val required: List<String>? = null,
    val description: String? = null
)

val SKEMA_SARAN = Skema(
    type = "OBJECT",
    properties = mapOf(
        "nama" to Skema(type = "STRING", description = "Nama masakan"),
        "bahan" to Skema(type = "ARRAY", items = Skema(type = "STRING")),
        "langkah" to Skema(type = "ARRAY", items = Skema(type = "STRING")),
        "perkiraanBiaya" to Skema(type = "INTEGER", description = "Perkiraan biaya dalam rupiah"),
        "lamaMasakMenit" to Skema(type = "INTEGER")
    ),
    required = listOf("nama", "bahan", "langkah", "perkiraanBiaya", "lamaMasakMenit")
)

@Serializable
data class Bagian(val text: String)

@Serializable
data class Konten(val parts: List<Bagian>, val role: String = "user")

@Serializable
data class KonfigurasiGenerasi(
    val responseMimeType: String = "application/json",
    val responseSchema: Skema = SKEMA_SARAN,
    val temperature: Double = 0.4
)

@Serializable
data class GeminiPermintaan(
    val contents: List<Konten>,
    val generationConfig: KonfigurasiGenerasi = KonfigurasiGenerasi()
)

@Serializable
data class Kandidat(val content: Konten? = null)

@Serializable
data class GeminiRespons(val candidates: List<Kandidat> = emptyList())
