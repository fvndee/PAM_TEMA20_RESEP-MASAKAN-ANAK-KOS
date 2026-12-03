package com.example.p10

import com.example.p10.ai.AsistenGagal
import com.example.p10.ai.AsistenResep
import com.example.p10.data.RepositoriResep
import com.example.p10.data.jaringan.SumberResep
import com.example.p10.data.lokal.DriverFactory
import com.example.p10.di.dataModule
import com.example.p10.di.uiModule
import com.example.p10.dto.resepAwal
import com.example.p10.model.StatusResep
import com.example.p10.ui.AsistenViewModel
import com.example.p10.ui.DaftarUiState
import com.example.p10.ui.DaftarViewModel
import com.example.p10.ui.DetailUiState
import com.example.p10.ui.DetailViewModel
import com.example.p10.ui.FormResepViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class ModulAplikasiTest {
    private val sumber = SumberPalsu()

    private fun mulaiKoin(): Koin {
        val modulUji = module {
            single<SumberResep> { sumber }
            single<AsistenResep> { AsistenGagal() }
        }
        return startKoin { modules(dataModule(DriverFactory(null)), uiModule, modulUji) }.koin
    }

    @BeforeTest
    fun siapkan() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun bereskan() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun semuaObjekBisaDibuat() {
        val koin = mulaiKoin()
        assertNotNull(koin.get<RepositoriResep>())
        assertNotNull(koin.get<DaftarViewModel>())
        assertNotNull(koin.get<FormResepViewModel>())
        assertNotNull(koin.get<AsistenViewModel>())
        assertNotNull(koin.get<DetailViewModel> { parametersOf(1) })
    }

    @Test
    fun modulUjiMenggantiVersiAsli() {
        val koin = mulaiKoin()
        assertIs<SumberPalsu>(koin.get<SumberResep>())
        assertIs<AsistenGagal>(koin.get<AsistenResep>())
    }

    @Test
    fun daftarBerhasilMemuatDariServer() = runTest {
        val vm = mulaiKoin().get<DaftarViewModel>()
        vm.muat()
        val state = vm.uiState.first { it is DaftarUiState.Berhasil } as DaftarUiState.Berhasil
        assertEquals(resepAwal.size, state.semua.size)
    }

    @Test
    fun daftarGagalSaatOfflineDanDatabaseKosong() = runTest {
        sumber.gagal = true
        val vm = mulaiKoin().get<DaftarViewModel>()
        vm.muat()
        assertEquals(DaftarUiState.Gagal("Tidak bisa terhubung ke server"), vm.uiState.first { it is DaftarUiState.Gagal })
    }

    @Test
    fun detailBisaMenyetujuiResep() = runTest {
        val koin = mulaiKoin()
        koin.get<RepositoriResep>().segarkan()
        val id = resepAwal.first().id
        val vm = koin.get<DetailViewModel> { parametersOf(id) }
        vm.uiState.first { it is DetailUiState.Ada }
        vm.setujui()
        val state = vm.uiState.first { it is DetailUiState.Ada && it.resep.status == StatusResep.Disetujui }
        assertIs<DetailUiState.Ada>(state)
    }
}
