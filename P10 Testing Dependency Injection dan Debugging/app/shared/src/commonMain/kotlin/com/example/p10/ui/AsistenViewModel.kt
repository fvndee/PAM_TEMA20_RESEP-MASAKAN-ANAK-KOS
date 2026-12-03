package com.example.p10.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.p10.ai.AsistenResep
import com.example.p10.ai.SaranResep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AsistenUiState {
    data object Kosong : AsistenUiState()
    data object Memuat : AsistenUiState()
    data class Saran(val saran: SaranResep) : AsistenUiState()
    data class Gagal(val pesan: String) : AsistenUiState()
}

class AsistenViewModel(private val asisten: AsistenResep) : ViewModel() {
    private val _uiState = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val uiState: StateFlow<AsistenUiState> = _uiState.asStateFlow()

    fun minta(bahan: String, budget: String) {
        val daftarBahan = bahan.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val budgetRupiah = budget.toIntOrNull() ?: 0
        if (daftarBahan.isEmpty() || budgetRupiah <= 0) {
            _uiState.value = AsistenUiState.Gagal("Isi bahan dan budget dulu")
            return
        }
        _uiState.value = AsistenUiState.Memuat
        viewModelScope.launch {
            _uiState.value = asisten.sarankan(daftarBahan, budgetRupiah).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { AsistenUiState.Gagal(it.message ?: "Asisten gagal menjawab") }
            )
        }
    }
}
