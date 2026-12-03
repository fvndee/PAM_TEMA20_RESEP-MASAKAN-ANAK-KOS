package com.example.p8

import com.example.p8.platform.Pemberitahu
import com.example.p8.platform.PemberitahuPalsu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FiturPlatformTest {

    @Test
    fun pemberitahuPalsuMencatatPesan() {
        val palsu = PemberitahuPalsu()
        val pemberitahu: Pemberitahu = palsu
        pemberitahu.beritahu("Resep Mie Rebus tersimpan")
        assertEquals(listOf("Resep Mie Rebus tersimpan"), palsu.pesanTerkirim)
    }

    @Test
    fun pemberitahuPalsuAwalnyaKosong() {
        assertTrue(PemberitahuPalsu().pesanTerkirim.isEmpty())
    }
}
