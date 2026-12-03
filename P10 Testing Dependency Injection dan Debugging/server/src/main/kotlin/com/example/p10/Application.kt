package com.example.p10

import com.example.p10.dto.ResepBaruDto
import com.example.p10.dto.ResepDto
import com.example.p10.dto.UbahStatusDto
import com.example.p10.dto.kategoriAwal
import com.example.p10.dto.resepAwal
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.routing

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

class GudangResep(awal: List<ResepDto> = resepAwal) {
    private val daftar = awal.toMutableList()

    @Synchronized
    fun semua(): List<ResepDto> = daftar.toList()

    @Synchronized
    fun cari(id: Int): ResepDto? = daftar.find { it.id == id }

    @Synchronized
    fun tambah(baru: ResepBaruDto): ResepDto {
        val resep = ResepDto(
            id = (daftar.maxOfOrNull { it.id } ?: 0) + 1,
            nama = baru.nama,
            deskripsi = baru.deskripsi,
            bahan = baru.bahan,
            langkah = baru.langkah,
            waktuMasakMenit = baru.waktuMasakMenit,
            estimasiBiaya = baru.estimasiBiaya,
            porsi = baru.porsi,
            alatMasak = baru.alatMasak,
            kategori = kategoriAwal.find { it.id == baru.kategoriId } ?: kategoriAwal.first(),
            status = "Diajukan"
        )
        daftar.add(resep)
        return resep
    }

    @Synchronized
    fun ubahStatus(id: Int, status: String): ResepDto? {
        val urutan = daftar.indexOfFirst { it.id == id }
        if (urutan < 0) return null
        daftar[urutan] = daftar[urutan].copy(status = status)
        return daftar[urutan]
    }
}

fun Application.module(gudang: GudangResep = GudangResep()) {
    install(ContentNegotiation) {
        json()
    }
    routing {
        get("/") {
            call.respondText(sayHello("Ktor"))
        }
        get("/resep") {
            call.respond(gudang.semua())
        }
        get("/resep/{id}") {
            val resep = call.parameters["id"]?.toIntOrNull()?.let { gudang.cari(it) }
            if (resep == null) call.respond(HttpStatusCode.NotFound, mapOf("pesan" to "Resep tidak ditemukan"))
            else call.respond(resep)
        }
        post("/resep") {
            val baru = call.receive<ResepBaruDto>()
            if (baru.nama.isBlank() || baru.bahan.isEmpty()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("pesan" to "Nama dan bahan wajib diisi"))
            } else {
                call.respond(HttpStatusCode.Created, gudang.tambah(baru))
            }
        }
        put("/resep/{id}/status") {
            val id = call.parameters["id"]?.toIntOrNull()
            val status = call.receive<UbahStatusDto>().status
            if (status !in listOf("Diajukan", "Disetujui", "Ditolak")) {
                call.respond(HttpStatusCode.BadRequest, mapOf("pesan" to "Status tidak dikenal"))
                return@put
            }
            val resep = id?.let { gudang.ubahStatus(it, status) }
            if (resep == null) call.respond(HttpStatusCode.NotFound, mapOf("pesan" to "Resep tidak ditemukan"))
            else call.respond(resep)
        }
    }
}
