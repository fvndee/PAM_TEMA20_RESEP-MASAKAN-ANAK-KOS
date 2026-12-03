package com.example.p10.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.p10.model.StatusResep
import org.jetbrains.compose.resources.painterResource
import p10.app.shared.generated.resources.Res
import p10.app.shared.generated.resources.ic_tambah

@Composable
fun LayarDaftar(
    state: DaftarUiState,
    cobaLagi: () -> Unit,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
                Icon(painterResource(Res.drawable.ic_tambah), contentDescription = "Tambah resep")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(16.dp)) {
                Text("Resep Anak Kos", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                if (state is DaftarUiState.Berhasil) {
                    val disetujui = state.semua.count { it.status is StatusResep.Disetujui }
                    Text("$disetujui dari ${state.semua.size} resep sudah disetujui", color = Color.Gray)
                    Text("Resep terbaru di paling atas", fontSize = 13.sp, color = Color.Gray)
                    state.pesanOffline?.let {
                        Text("$it. Menampilkan data terakhir yang tersimpan.", fontSize = 13.sp, color = Color(0xFFC62828))
                    }
                }
            }
            when (state) {
                DaftarUiState.Memuat -> PesanTengah { CircularProgressIndicator() }
                DaftarUiState.Kosong -> PesanTengah { Text("Belum ada resep.", color = Color.Gray) }
                is DaftarUiState.Gagal -> PesanTengah {
                    Text(state.pesan, color = Color(0xFFC62828))
                    Button(onClick = cobaLagi) { Text("Coba lagi") }
                }
                is DaftarUiState.Berhasil -> DaftarResep(
                    semua = state.semua.sortedByDescending { it.id },
                    onPilih = { bukaDetail(it.id) }
                )
            }
        }
    }
}

@Composable
private fun PesanTengah(isi: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        isi()
    }
}
