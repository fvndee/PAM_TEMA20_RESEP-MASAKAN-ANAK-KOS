package com.example.p10.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.p10.ai.SaranResep

@Composable
fun LayarAsisten(state: AsistenUiState, onMinta: (String, String) -> Unit) {
    var bahan by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Asisten Resep", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Tulis bahan yang tersisa di kamar kos, asisten menyarankan resep yang bisa dibuat.")
        KolomTeks("Bahan yang ada, pisahkan dengan koma", bahan, { bahan = it })
        KolomTeks("Budget (Rp)", budget, { budget = it.filter { c -> c.isDigit() }.take(7) }, angka = true)
        Button(
            onClick = { onMinta(bahan, budget) },
            enabled = state !is AsistenUiState.Memuat,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Minta saran")
        }
        when (state) {
            AsistenUiState.Kosong -> Text("Contoh: telur, kecap, nasi. Budget 10000.", color = Color.Gray)
            AsistenUiState.Memuat -> CircularProgressIndicator()
            is AsistenUiState.Saran -> KartuSaran(state.saran)
            is AsistenUiState.Gagal -> Text("Gagal: ${state.pesan}", color = Color(0xFFC62828))
        }
    }
}

@Composable
fun KartuSaran(saran: SaranResep) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(saran.nama, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("${formatRupiah(saran.perkiraanBiaya)}, ${saran.lamaMasakMenit} menit", color = Color.Gray)
            Text("Bahan", style = MaterialTheme.typography.titleSmall)
            saran.bahan.forEach { Text("• $it") }
            Text("Langkah", style = MaterialTheme.typography.titleSmall)
            saran.langkah.forEachIndexed { urutan, langkah -> Text("${urutan + 1}. $langkah") }
        }
    }
}
