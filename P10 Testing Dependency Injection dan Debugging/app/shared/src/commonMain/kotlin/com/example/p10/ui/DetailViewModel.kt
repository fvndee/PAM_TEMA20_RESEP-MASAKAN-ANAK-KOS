package com.example.p10.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.p10.data.RepositoriResep
import com.example.p10.data.jaringan.pesanUntuk
import com.example.p10.model.Resep
import com.example.p10.model.StatusResep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class DetailUiState {
    data object Memuat : DetailUiState()
    data class Ada(val resep: Resep, val pesan: String? = null) : DetailUiState()
    data object TidakDitemukan : DetailUiState()
}

class DetailViewModel(
    private val id: Int,
    private val repositori: RepositoriResep
) : ViewModel() {
    private val pesan = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetailUiState> =
        combine(repositori.pantauSatu(id), pesan) { resep, galat ->
            if (resep == null) DetailUiState.TidakDitemukan else DetailUiState.Ada(resep, galat)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)

    fun setujui() = ubah(StatusResep.Disetujui)

    fun tolak() = ubah(StatusResep.Ditolak)

    private fun ubah(status: StatusResep) {
        viewModelScope.launch {
            pesan.value = null
            try {
                repositori.ubahStatus(id, status)
            } catch (galat: Exception) {
                pesan.value = pesanUntuk(galat)
            }
        }
    }
}
