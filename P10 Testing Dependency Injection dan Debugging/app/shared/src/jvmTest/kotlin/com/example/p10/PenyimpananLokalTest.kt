package com.example.p10

import com.example.p10.data.RepositoriResep
import com.example.p10.data.jaringan.SumberResep
import com.example.p10.data.lokal.DrafResep
import com.example.p10.data.lokal.DriverFactory
import com.example.p10.data.lokal.buatDatabase
import com.example.p10.data.lokal.keEntity
import com.example.p10.dto.ResepBaruDto
import com.example.p10.dto.ResepDto
import com.example.p10.data.daftarKategori
import com.example.p10.dto.resepAwal
import com.example.p10.model.StatusResep
import com.example.p10.ui.FormResepUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SumberPalsu(var gagal: Boolean = false) : SumberResep {
    private val data = resepAwal.toMutableList()

    private fun cekJaringan() {
        if (gagal) throw IOException("mode pesawat")
    }

    override suspend fun ambilSemua(): List<ResepDto> {
        cekJaringan()
        return data.toList()
    }

    override suspend fun ambilSatu(id: Int): ResepDto {
        cekJaringan()
        return data.first { it.id == id }
    }

    override suspend fun tambah(baru: ResepBaruDto): ResepDto {
        cekJaringan()
        val resep = data.first().copy(id = data.maxOf { it.id } + 1, nama = baru.nama, status = "Diajukan")
        data.add(resep)
        return resep
    }

    override suspend fun ubahStatus(id: Int, status: String): ResepDto {
        cekJaringan()
        val resep = data.first { it.id == id }.copy(status = status)
        data[data.indexOfFirst { it.id == id }] = resep
        return resep
    }
}

class PenyimpananLokalTest {
    private val db = buatDatabase(DriverFactory(null))
    private val sumber = SumberPalsu()
    private val repositori = RepositoriResep(sumber, db)

    @Test
    fun simpanDuaKaliDenganIdSamaHanyaSatuBaris() {
        val resep = resepAwal.first()
        db.resepQueries.simpan(resep.keEntity())
        db.resepQueries.simpan(resep.copy(nama = "Nama baru").keEntity())
        val semua = db.resepQueries.semua().executeAsList()
        assertEquals(1, semua.size)
        assertEquals("Nama baru", semua.first().nama)
    }

    @Test
    fun segarkanMengisiDatabase() = runTest {
        repositori.segarkan()
        assertEquals(resepAwal.size, repositori.pantauSemua().first().size)
    }

    @Test
    fun dataLamaTetapAdaKalauJaringanGagal() = runTest {
        repositori.segarkan()
        sumber.gagal = true
        assertFailsWith<IOException> { repositori.segarkan() }
        assertEquals(resepAwal.size, repositori.pantauSemua().first().size)
    }

    @Test
    fun ubahStatusTersimpanDiDatabase() = runTest {
        repositori.segarkan()
        repositori.ubahStatus(1, StatusResep.Ditolak)
        assertEquals(StatusResep.Ditolak, repositori.pantauSatu(1).first()?.status)
    }

    @Test
    fun drafTersimpanLaluDihapus() {
        val draf = DrafResep(db)
        draf.simpan(FormResepUiState(nama = "Mie goreng", bahan = "Mie, Telur", kategori = daftarKategori[1]))
        val diambil = draf.ambil()
        assertEquals("Mie goreng", diambil?.nama)
        assertEquals(2, diambil?.kategori?.id)
        draf.hapus()
        assertNull(draf.ambil())
    }
}
