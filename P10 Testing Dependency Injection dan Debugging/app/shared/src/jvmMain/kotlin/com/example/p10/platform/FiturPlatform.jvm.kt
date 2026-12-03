package com.example.p10.platform

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import java.awt.Toolkit

actual fun getar() {
    Toolkit.getDefaultToolkit().beep()
}

@Composable
actual fun TombolFoto(onFotoDiambil: (ImageBitmap) -> Unit, modifier: Modifier) {
    OutlinedButton(onClick = {}, enabled = false, modifier = modifier) {
        Text("Kamera tidak tersedia di desktop")
    }
}
