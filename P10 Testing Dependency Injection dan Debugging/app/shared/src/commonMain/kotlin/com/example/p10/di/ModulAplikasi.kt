package com.example.p10.di

import com.example.p10.ai.AsistenGemini
import com.example.p10.ai.AsistenPalsu
import com.example.p10.ai.AsistenResep
import com.example.p10.ai.GEMINI_API_KEY
import com.example.p10.data.RepositoriResep
import com.example.p10.data.jaringan.SumberResep
import com.example.p10.data.jaringan.ApiResep
import com.example.p10.data.jaringan.buatClient
import com.example.p10.data.lokal.DrafResep
import com.example.p10.data.lokal.DriverFactory
import com.example.p10.data.lokal.buatDatabase
import com.example.p10.platform.Pemberitahu
import com.example.p10.platform.PemberitahuGetar
import com.example.p10.ui.AsistenViewModel
import com.example.p10.ui.DaftarViewModel
import com.example.p10.ui.DetailViewModel
import com.example.p10.ui.FormResepViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

fun dataModule(pabrik: DriverFactory): Module = module {
    single { buatDatabase(pabrik) }
    single { buatClient() }
    single<SumberResep> { ApiResep(get()) }
    single { RepositoriResep(get(), get()) }
    single { DrafResep(get()) }
    single<AsistenResep> { if (GEMINI_API_KEY.isBlank()) AsistenPalsu() else AsistenGemini(get(), GEMINI_API_KEY) }
    single<Pemberitahu> { PemberitahuGetar() }
}

val uiModule: Module = module {
    viewModelOf(::DaftarViewModel)
    viewModelOf(::FormResepViewModel)
    viewModelOf(::AsistenViewModel)
    viewModel { (id: Int) -> DetailViewModel(id, get()) }
}
