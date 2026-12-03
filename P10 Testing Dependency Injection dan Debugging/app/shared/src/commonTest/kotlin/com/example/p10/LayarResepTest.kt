package com.example.p10

import com.example.p10.data.jaringan.artiStatus
import com.example.p10.data.jaringan.teksKeStatus
import com.example.p10.data.daftarKategori
import com.example.p10.data.resepContoh
import com.example.p10.model.StatusResep
import com.example.p10.ui.FormResepUiState
import com.example.p10.ui.formatRupiah
import com.example.p10.ui.keResepBaru
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LayarResepTest {

    private val isianLengkap = FormResepUiState(
        nama = "Telur Ceplok Kecap",
        deskripsi = "Lauk lima menit",
        bahan = "Telur, Kecap, Minyak",
        langkah = "Panaskan minyak\nCeplok telur\nSiram kecap",
        waktuMasak = "5",
        estimasiBiaya = "4000",
        porsi = "1",
        alatMasak = "Teflon"
    )

    @Test
    fun formatRupiahMemakaiTitikRibuan() {
        assertEquals("Rp500", formatRupiah(500))
        assertEquals("Rp8.000", formatRupiah(8000))
        assertEquals("Rp1.250.000", formatRupiah(1250000))
    }

    @Test
    fun dataContohPunyaMinimalSepuluhResep() {
        assertTrue(resepContoh.size >= 10)
        assertEquals(resepContoh.size, resepContoh.map { it.id }.toSet().size)
    }

    @Test
    fun formLengkapBisaDisimpan() {
        assertTrue(isianLengkap.bisaSimpan)
        assertEquals(listOf("Telur", "Kecap", "Minyak"), isianLengkap.daftarBahan)
        assertEquals(3, isianLengkap.daftarLangkah.size)
    }

    @Test
    fun formTidakBisaDisimpanKalauAdaYangKurang() {
        assertFalse(FormResepUiState().bisaSimpan)
        assertFalse(isianLengkap.copy(nama = "Te").bisaSimpan)
        assertTrue(isianLengkap.copy(nama = "Te").namaTerlaluPendek)
        assertFalse(isianLengkap.copy(bahan = " , ").bisaSimpan)
        assertFalse(isianLengkap.copy(estimasiBiaya = "0").bisaSimpan)
        assertFalse(isianLengkap.copy(sedangMenyimpan = true).bisaSimpan)
    }

    @Test
    fun statusDariServerDiubahKeStatusResep() {
        assertEquals(StatusResep.Disetujui, teksKeStatus("Disetujui"))
        assertEquals(StatusResep.Ditolak, teksKeStatus("Ditolak"))
        assertEquals(StatusResep.Diajukan, teksKeStatus("Diajukan"))
    }

    @Test
    fun artiKodeStatusHttp() {
        assertEquals("Berhasil", artiStatus(200))
        assertEquals("Resep tidak ditemukan", artiStatus(404))
        assertEquals("Server sedang bermasalah", artiStatus(503))
    }

    @Test
    fun isianFormDiubahJadiResepBaru() {
        val baru = isianLengkap.keResepBaru()
        assertEquals("Telur Ceplok Kecap", baru.nama)
        assertEquals(listOf("Telur", "Kecap", "Minyak"), baru.bahan)
        assertEquals(daftarKategori.first().id, baru.kategoriId)
    }
}
