package com.example.p10.data.jaringan

import com.example.p10.alamatServer
import com.example.p10.dto.ResepBaruDto
import com.example.p10.dto.ResepDto
import com.example.p10.dto.UbahStatusDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

fun buatClient(): HttpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
        })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
    }
}

interface SumberResep {
    suspend fun ambilSemua(): List<ResepDto>
    suspend fun ambilSatu(id: Int): ResepDto
    suspend fun tambah(baru: ResepBaruDto): ResepDto
    suspend fun ubahStatus(id: Int, status: String): ResepDto
}

class ApiResep(
    private val client: HttpClient,
    private val alamat: String = alamatServer
) : SumberResep {
    override suspend fun ambilSemua(): List<ResepDto> = client.get("$alamat/resep").body()

    override suspend fun ambilSatu(id: Int): ResepDto = client.get("$alamat/resep/$id").body()

    override suspend fun tambah(baru: ResepBaruDto): ResepDto = client.post("$alamat/resep") {
        contentType(ContentType.Application.Json)
        setBody(baru)
    }.body()

    override suspend fun ubahStatus(id: Int, status: String): ResepDto = client.put("$alamat/resep/$id/status") {
        contentType(ContentType.Application.Json)
        setBody(UbahStatusDto(status))
    }.body()
}

fun artiStatus(kode: Int): String = when (kode) {
    in 200..299 -> "Berhasil"
    in 300..399 -> "Dialihkan ke alamat lain"
    404 -> "Resep tidak ditemukan"
    in 400..499 -> "Permintaan salah"
    in 500..599 -> "Server sedang bermasalah"
    else -> "Kode tidak dikenal"
}

fun pesanUntuk(galat: Throwable): String = when (galat) {
    is ClientRequestException -> artiStatus(galat.response.status.value)
    is ServerResponseException -> artiStatus(galat.response.status.value)
    is HttpRequestTimeoutException, is ConnectTimeoutException -> "Server terlalu lama menjawab, coba lagi"
    is ContentConvertException, is SerializationException -> "Format data dari server tidak sesuai"
    is IOException -> "Tidak bisa terhubung ke server"
    else -> galat.message ?: "Terjadi kesalahan"
}
