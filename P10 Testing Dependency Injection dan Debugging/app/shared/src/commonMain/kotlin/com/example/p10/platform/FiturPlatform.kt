package com.example.p10.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap

expect fun getar()

@Composable
expect fun TombolFoto(onFotoDiambil: (ImageBitmap) -> Unit, modifier: Modifier = Modifier)

interface Pemberitahu {
    fun beritahu(pesan: String)
}

class PemberitahuPalsu : Pemberitahu {
    val pesanTerkirim = mutableListOf<String>()

    override fun beritahu(pesan: String) {
        pesanTerkirim.add(pesan)
    }
}

class PemberitahuGetar : Pemberitahu {
    override fun beritahu(pesan: String) {
        println(pesan)
        getar()
    }
}
