package com.example.p6

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.concurrent.atomic.AtomicInteger

private data class ResepApi(
    val id: Int,
    val nama: String,
    val deskripsi: String,
    val bahan: List<String>,
    val langkah: List<String>,
    val waktuMasakMenit: Int,
    val estimasiBiaya: Int,
    val porsi: Int,
    val alatMasak: String,
    val kategori: String,
    val status: String = "Diajukan"
)

private class ResepStore {
    private val nextId = AtomicInteger(4)
    private val data = mutableListOf(
        ResepApi(1, "Nasi Goreng Telur", "Andalan akhir bulan", listOf("Nasi", "Telur", "Kecap"), listOf("Tumis bawang", "Masukkan nasi"), 10, 8000, 1, "Penggorengan", "Hemat Banget"),
        ResepApi(2, "Mie Rebus Spesial", "Mie instan plus sayur", listOf("Mie instan", "Telur", "Sawi"), listOf("Rebus air", "Masukkan mie"), 7, 6000, 1, "Panci", "Hemat Banget", "Disetujui"),
        ResepApi(3, "Nasi Telur Rice Cooker", "Masak nasi dan telur sekaligus", listOf("Beras", "Telur"), listOf("Masak beras", "Taruh telur"), 25, 7000, 1, "Rice cooker", "Tanpa Kompor")
    )

    @Synchronized fun all() = data.toList()
    @Synchronized fun find(id: Int) = data.firstOrNull { it.id == id }
    @Synchronized fun add(recipe: ResepApi) = recipe.copy(id = nextId.getAndIncrement()).also(data::add)
    @Synchronized fun updateStatus(id: Int, status: String) = data.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { index -> data[index] = data[index].copy(status = status); data[index] }
    @Synchronized fun delete(id: Int) = data.removeIf { it.id == id }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module).start(wait = true)
}

fun Application.module() {
    val store = ResepStore()
    routing {
        get("/") { call.respondText("Resep API aktif") }
        route("/api/resep") {
            get { call.respondText(store.all().joinToString(prefix = "[", postfix = "]") { it.toJson() }, ContentType.Application.Json) }
            get("{id}") {
                val recipe = call.parameters["id"]?.toIntOrNull()?.let(store::find)
                if (recipe == null) call.respond(HttpStatusCode.NotFound) else call.respondText(recipe.toJson(), ContentType.Application.Json)
            }
            post {
                val recipe = parseRecipe(call.receiveText())
                if (recipe == null) call.respond(HttpStatusCode.BadRequest) else call.respondText(store.add(recipe).toJson(), ContentType.Application.Json, HttpStatusCode.Created)
            }
            put("{id}/status") {
                val id = call.parameters["id"]?.toIntOrNull()
                val status = call.receiveText().trim().removeSurrounding("\"", "\"")
                val updated = if (id == null || status !in setOf("Diajukan", "Disetujui", "Ditolak")) null else store.updateStatus(id, status)
                if (updated == null) call.respond(HttpStatusCode.NotFound) else call.respondText(updated.toJson(), ContentType.Application.Json)
            }
            delete("{id}") {
                val deleted = call.parameters["id"]?.toIntOrNull()?.let(store::delete) == true
                call.respond(if (deleted) HttpStatusCode.NoContent else HttpStatusCode.NotFound)
            }
        }
    }
}

private fun parseRecipe(body: String): ResepApi? {
    fun value(key: String) = Regex("\\\"$key\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"").find(body)?.groupValues?.get(1)
    val nama = value("nama") ?: return null
    return ResepApi(0, nama, value("deskripsi") ?: "", emptyList(), emptyList(), 0, 0, 1, value("alatMasak") ?: "", value("kategori") ?: "Hemat Banget")
}

private fun ResepApi.toJson() = """{"id":$id,"nama":"${nama.jsonEscape()}","deskripsi":"${deskripsi.jsonEscape()}","bahan":${bahan.jsonArray()},"langkah":${langkah.jsonArray()},"waktuMasakMenit":$waktuMasakMenit,"estimasiBiaya":$estimasiBiaya,"porsi":$porsi,"alatMasak":"${alatMasak.jsonEscape()}","kategori":"${kategori.jsonEscape()}","status":"$status"}"""
private fun List<String>.jsonArray() = joinToString(prefix = "[\"", postfix = "\"]", separator = "\",\"") { it.jsonEscape() }
private fun String.jsonEscape() = replace("\\", "\\\\").replace("\"", "\\\"")