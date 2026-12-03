package com.example.p7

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
import com.example.p7.data.RepositoriResep
import com.example.p7.data.jaringan.ApiResep
import com.example.p7.data.jaringan.buatClient
import com.example.p7.data.lokal.DrafResep
import com.example.p7.data.lokal.DriverFactory
import com.example.p7.data.lokal.buatDatabase
import com.example.p7.nav.RuteAsisten
import com.example.p7.nav.RuteBeranda
import com.example.p7.nav.RuteDetail
import com.example.p7.nav.RuteForm
import com.example.p7.nav.RuteProfil
import com.example.p7.nav.daftarTab
import com.example.p7.nav.pindahTab
import com.example.p7.ui.DaftarViewModel
import com.example.p7.ui.DetailViewModel
import com.example.p7.ui.FormResepScreen
import com.example.p7.ui.FormResepViewModel
import com.example.p7.ui.LayarAsisten
import com.example.p7.ui.LayarDaftar
import com.example.p7.ui.LayarDetail
import com.example.p7.ui.LayarProfil
import org.jetbrains.compose.resources.painterResource

@Composable
fun App(pabrik: DriverFactory) {
    val database = remember { buatDatabase(pabrik) }
    val repositori = remember { RepositoriResep(ApiResep(buatClient()), database) }
    val draf = remember { DrafResep(database) }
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
