package com.example.p8

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.p8.data.RepositoriResep
import com.example.p8.data.jaringan.ApiResep
import com.example.p8.data.jaringan.buatClient
import com.example.p8.data.lokal.DrafResep
import com.example.p8.data.lokal.DriverFactory
import com.example.p8.data.lokal.buatDatabase
import com.example.p8.nav.RuteAsisten
import com.example.p8.platform.PemberitahuGetar
import com.example.p8.nav.RuteBeranda
import com.example.p8.nav.RuteDetail
import com.example.p8.nav.RuteForm
import com.example.p8.nav.RuteProfil
import com.example.p8.nav.daftarTab
import com.example.p8.nav.pindahTab
import com.example.p8.ui.DaftarViewModel
import com.example.p8.ui.DetailViewModel
import com.example.p8.ui.FormResepScreen
import com.example.p8.ui.FormResepViewModel
import com.example.p8.ui.LayarAsisten
import com.example.p8.ui.LayarDaftar
import com.example.p8.ui.LayarDetail
import com.example.p8.ui.LayarProfil
import org.jetbrains.compose.resources.painterResource

@Composable
fun App(pabrik: DriverFactory) {
    val database = remember { buatDatabase(pabrik) }
    val repositori = remember { RepositoriResep(ApiResep(buatClient()), database) }
    val draf = remember { DrafResep(database) }
    val pemberitahu = remember { PemberitahuGetar() }
    MaterialTheme {
        val nav = rememberNavController()
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val entry by nav.currentBackStackEntryAsState()
                    daftarTab.forEach { tab ->
                        NavigationBarItem(
                            selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                            onClick = { pindahTab(nav, tab.rute) },
                            icon = { Icon(painterResource(tab.ikon), contentDescription = null) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = RuteBeranda,
                modifier = Modifier.padding(padding)
            ) {
                composable<RuteBeranda> {
                    val vm = viewModel { DaftarViewModel(repositori) }
                    LaunchedEffect(Unit) { vm.muat() }
                    val state by vm.uiState.collectAsState()
                    LayarDaftar(
                        state = state,
                        cobaLagi = vm::muat,
                        bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                        bukaForm = { nav.navigate(RuteForm) }
                    )
                }
                composable<RuteDetail> { entry ->
                    val id = entry.toRoute<RuteDetail>().id
                    val vm = viewModel { DetailViewModel(id, repositori) }
                    val state by vm.uiState.collectAsState()
                    LayarDetail(
                        state = state,
                        kembali = { nav.popBackStack() },
                        onSetujui = vm::setujui,
                        onTolak = vm::tolak
                    )
                }
                composable<RuteForm> {
                    FormResepScreen(
                        vm = viewModel { FormResepViewModel(repositori, draf) },
                        pemberitahu = pemberitahu,
                        kembali = { nav.popBackStack() },
                        selesai = { idBaru ->
                            nav.navigate(RuteDetail(idBaru)) {
                                popUpTo<RuteBeranda>()
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable<RuteAsisten> { LayarAsisten() }
                composable<RuteProfil> { LayarProfil() }
            }
        }
    }
}
