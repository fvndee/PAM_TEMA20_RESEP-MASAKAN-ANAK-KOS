package com.example.p10.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

interface AsistenResep {
    suspend fun sarankan(bahan: List<String>, budgetRupiah: Int): Result<SaranResep>
}

class AsistenPalsu : AsistenResep {
    override suspend fun sarankan(bahan: List<String>, budgetRupiah: Int): Result<SaranResep> {
        delay(800)
        val teks = bahan.joinToString(" ").lowercase()
        val saran = when {
            "mie" in teks -> SaranResep(
                nama = "Mie Rebus Kuah Telur",
                bahan = listOf("Mie instan", "Telur", "Sawi"),
                langkah = listOf("Rebus air", "Masukkan mie dan sawi", "Pecahkan telur lalu aduk"),
                perkiraanBiaya = 6000,
                lamaMasakMenit = 7
            )
            "telur" in teks -> SaranResep(
                nama = "Telur Dadar Kecap",
                bahan = listOf("Telur", "Kecap", "Bawang merah"),
                langkah = listOf("Kocok telur dengan bawang", "Goreng sampai matang", "Siram kecap"),
                perkiraanBiaya = 5000,
                lamaMasakMenit = 10
            )
            else -> SaranResep(
                nama = "Nasi Liwet Rice Cooker",
                bahan = listOf("Beras", "Bawang putih", "Garam"),
                langkah = listOf("Cuci beras", "Masukkan bawang dan garam", "Masak di rice cooker"),
                perkiraanBiaya = 7000,
                lamaMasakMenit = 30
            )
        }
        return Result.success(saran.copy(perkiraanBiaya = minOf(saran.perkiraanBiaya, budgetRupiah)))
    }
}

class AsistenGagal : AsistenResep {
    override suspend fun sarankan(bahan: List<String>, budgetRupiah: Int): Result<SaranResep> =
        Result.failure(IllegalStateException("Asisten sedang tidak tersedia"))
}

class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String,
    private val model: String = "gemini-2.5-flash"
) : AsistenResep {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun sarankan(bahan: List<String>, budgetRupiah: Int): Result<SaranResep> = runCatching {
        val respons: GeminiRespons = client.post("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent") {
            header("x-goog-api-key", kunci)
            contentType(ContentType.Application.Json)
            setBody(GeminiPermintaan(contents = listOf(Konten(parts = listOf(Bagian(susunPromptResep(bahan, budgetRupiah)))))))
        }.body()
        val teks = respons.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: error("Gemini tidak memberi jawaban")
        json.decodeFromString<SaranResep>(teks)
    }
}
