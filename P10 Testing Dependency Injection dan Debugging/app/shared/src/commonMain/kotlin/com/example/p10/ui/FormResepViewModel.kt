package com.example.p10.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.p10.data.RepositoriResep
import com.example.p10.data.jaringan.pesanUntuk
import com.example.p10.data.lokal.DrafResep
import com.example.p10.model.KategoriResep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormResepViewModel(
    private val repositori: RepositoriResep,
    private val draf: DrafResep
) : ViewModel() {
    private val _uiState = MutableStateFlow(draf.ambil() ?: FormResepUiState())
    val uiState: StateFlow<FormResepUiState> = _uiState.asStateFlow()

    fun ubahNama(teks: String) = ubah { it.copy(nama = teks.take(40)) }

    fun ubahDeskripsi(teks: String) = ubah { it.copy(deskripsi = teks.take(80)) }

    fun ubahBahan(teks: String) = ubah { it.copy(bahan = teks) }

    fun ubahLangkah(teks: String) = ubah { it.copy(langkah = teks) }

    fun ubahWaktuMasak(teks: String) = ubah { it.copy(waktuMasak = hanyaAngka(teks, 3)) }

    fun ubahEstimasiBiaya(teks: String) = ubah { it.copy(estimasiBiaya = hanyaAngka(teks, 7)) }

    fun ubahPorsi(teks: String) = ubah { it.copy(porsi = hanyaAngka(teks, 2)) }

    fun ubahAlatMasak(teks: String) = ubah { it.copy(alatMasak = teks.take(30)) }

    fun pilihKategori(kategori: KategoriResep) = ubah { it.copy(kategori = kategori) }

    fun kosongkan() {
        draf.hapus()
        _uiState.value = FormResepUiState()
    }

    fun simpan() {
        val isian = _uiState.value
        if (!isian.bisaSimpan) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesan = null) }
            try {
                val idBaru = repositori.tambah(isian.keResepBaru())
                draf.hapus()
                _uiState.value = FormResepUiState(pesan = "Resep ${isian.nama.trim()} tersimpan", idTersimpan = idBaru)
            } catch (galat: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesan = pesanUntuk(galat)) }
            }
        }
    }

    private fun ubah(aksi: (FormResepUiState) -> FormResepUiState) {
        _uiState.update { aksi(it).copy(pesan = null) }
        draf.simpan(_uiState.value)
    }

    private fun hanyaAngka(teks: String, panjangMaksimal: Int) =
        teks.filter { it.isDigit() }.take(panjangMaksimal)
}
