package com.example.p10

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
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.p10.data.lokal.DriverFactory
import com.example.p10.nav.RuteAsisten
import com.example.p10.nav.RuteBeranda
import com.example.p10.nav.RuteDetail
import com.example.p10.nav.RuteForm
import com.example.p10.nav.RuteProfil
import com.example.p10.nav.daftarTab
import com.example.p10.nav.pindahTab
import com.example.p10.ui.AsistenViewModel
import com.example.p10.ui.DaftarViewModel
import com.example.p10.ui.DetailViewModel
import com.example.p10.ui.FormResepScreen
import com.example.p10.ui.FormResepViewModel
import com.example.p10.ui.LayarAsisten
import com.example.p10.ui.LayarDaftar
import com.example.p10.ui.LayarDetail
import com.example.p10.ui.LayarProfil
import com.example.p10.di.dataModule
import com.example.p10.di.uiModule
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun App(pabrik: DriverFactory) {
    KoinApplication(application = { modules(dataModule(pabrik), uiModule) }) {
        IsiApp()
    }
}

@Composable
fun IsiApp() {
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
                    val vm = koinViewModel<DaftarViewModel>()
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
                    val vm = koinViewModel<DetailViewModel>(key = "detail-$id") { parametersOf(id) }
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
                        vm = koinViewModel<FormResepViewModel>(),
                        pemberitahu = koinInject(),
                        kembali = { nav.popBackStack() },
                        selesai = { idBaru ->
                            nav.navigate(RuteDetail(idBaru)) {
                                popUpTo<RuteBeranda>()
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable<RuteAsisten> {
                    val vm = koinViewModel<AsistenViewModel>()
                    val state by vm.uiState.collectAsState()
                    LayarAsisten(state = state, onMinta = vm::minta)
                }
                composable<RuteProfil> { LayarProfil() }
            }
        }
    }
}
