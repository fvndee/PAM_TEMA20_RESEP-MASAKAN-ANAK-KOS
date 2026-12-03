package com.example.p10

import com.example.p10.ai.AsistenGagal
import com.example.p10.ai.AsistenPalsu
import com.example.p10.ai.GeminiPermintaan
import com.example.p10.ai.Bagian
import com.example.p10.ai.Konten
import com.example.p10.ai.susunPromptResep
import com.example.p10.ui.AsistenUiState
import com.example.p10.ui.AsistenViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenTest {
    private val penjadwal = StandardTestDispatcher()

    @BeforeTest
    fun siapkan() {
        Dispatchers.setMain(penjadwal)
    }

    @AfterTest
    fun bereskan() {
        Dispatchers.resetMain()
    }

    @Test
    fun promptMembungkusBahanDanMenyebutBudget() {
        val prompt = susunPromptResep(listOf("telur", "kecap"), 10000)
        assertTrue("<bahan>\ntelur, kecap\n</bahan>" in prompt)
        assertTrue("Rp10000" in prompt)
        assertTrue("PERAN:" in prompt && "ATURAN KELUARAN:" in prompt)
    }

    @Test
    fun permintaanGeminiMembawaSkemaJson() {
        val json = Json { encodeDefaults = true; explicitNulls = false }
        val teks = json.encodeToString(GeminiPermintaan.serializer(), GeminiPermintaan(listOf(Konten(listOf(Bagian("halo"))))))
        assertTrue("\"responseMimeType\":\"application/json\"" in teks)
        assertTrue("\"type\":\"ARRAY\"" in teks)
        assertTrue("null" !in teks)
    }

    @Test
    fun awalnyaKosong() {
        assertEquals(AsistenUiState.Kosong, AsistenViewModel(AsistenPalsu()).uiState.value)
    }

    @Test
    fun berhasilMenampilkanSaran() = runTest(penjadwal) {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("telur, kecap", "10000")
        assertEquals(AsistenUiState.Memuat, vm.uiState.value)
        advanceUntilIdle()
        val hasil = assertIs<AsistenUiState.Saran>(vm.uiState.value)
        assertEquals("Telur Dadar Kecap", hasil.saran.nama)
    }

    @Test
    fun gagalMenampilkanPesan() = runTest(penjadwal) {
        val vm = AsistenViewModel(AsistenGagal())
        vm.minta("telur", "5000")
        advanceUntilIdle()
        assertEquals(AsistenUiState.Gagal("Asisten sedang tidak tersedia"), vm.uiState.value)
    }

    @Test
    fun bahanKosongTidakDikirim() {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta(" , ", "10000")
        assertEquals(AsistenUiState.Gagal("Isi bahan dan budget dulu"), vm.uiState.value)
    }
}
