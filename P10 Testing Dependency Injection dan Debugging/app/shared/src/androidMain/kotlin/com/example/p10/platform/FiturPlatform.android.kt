package com.example.p10.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

object KonteksAplikasi {
    @SuppressLint("StaticFieldLeak")
    lateinit var konteks: Context
}

actual fun getar() {
    val konteks = KonteksAplikasi.konteks
    val penggetar = if (Build.VERSION.SDK_INT >= 31) {
        konteks.getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        konteks.getSystemService(Vibrator::class.java)
    }
    penggetar.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
}

@Composable
actual fun TombolFoto(onFotoDiambil: (ImageBitmap) -> Unit, modifier: Modifier) {
    val konteks = LocalContext.current
    var jumlahDitolak by rememberSaveable { mutableStateOf(0) }
    var pesan by rememberSaveable { mutableStateOf<String?>(null) }

    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto ->
        if (foto != null) onFotoDiambil(foto.asImageBitmap())
    }
    val mintaIzin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
        if (diizinkan) {
            pesan = null
            kamera.launch(null)
        } else {
            jumlahDitolak++
            val bolehTanyaLagi = (konteks as? Activity)
                ?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true
            pesan = if (bolehTanyaLagi) {
                "Izin kamera dibutuhkan untuk memotret masakan."
            } else {
                "Izin kamera ditolak. Buka pengaturan untuk mengizinkan."
            }
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(onClick = {
            val sudahBoleh = ContextCompat.checkSelfPermission(konteks, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            if (sudahBoleh) kamera.launch(null) else mintaIzin.launch(Manifest.permission.CAMERA)
        }) {
            Text("Foto masakan")
        }
        pesan?.let { Text(it) }
        if (jumlahDitolak >= 2) {
            OutlinedButton(onClick = {
                val buka = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.fromParts("package", konteks.packageName, null))
                konteks.startActivity(buka)
            }) {
                Text("Buka Pengaturan")
            }
        }
    }
}
