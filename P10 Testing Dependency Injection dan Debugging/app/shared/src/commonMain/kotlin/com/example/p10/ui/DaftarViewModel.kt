package com.example.p10.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.p10.data.RepositoriResep
import com.example.p10.data.jaringan.pesanUntuk
import com.example.p10.model.Resep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class DaftarUiState {
    data object Memuat : DaftarUiState()
    data object Kosong : DaftarUiState()
    data class Berhasil(val semua: List<Resep>, val pesanOffline: String? = null) : DaftarUiState()
    data class Gagal(val pesan: String) : DaftarUiState()
}

class DaftarViewModel(private val repositori: RepositoriResep) : ViewModel() {
    private val pesan = MutableStateFlow<String?>(null)
    private val sudahDicoba = MutableStateFlow(false)

    val uiState: StateFlow<DaftarUiState> =
        combine(repositori.pantauSemua(), pesan, sudahDicoba) { semua, galat, dicoba ->
            when {
                semua.isNotEmpty() -> DaftarUiState.Berhasil(semua, galat)
                !dicoba -> DaftarUiState.Memuat
                galat != null -> DaftarUiState.Gagal(galat)
                else -> DaftarUiState.Kosong
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DaftarUiState.Memuat)

    fun muat() {
        viewModelScope.launch {
            sudahDicoba.value = false
            pesan.value = null
            try {
                repositori.segarkan()
            } catch (galat: Exception) {
                pesan.value = pesanUntuk(galat)
            }
            sudahDicoba.value = true
        }
    }
}
