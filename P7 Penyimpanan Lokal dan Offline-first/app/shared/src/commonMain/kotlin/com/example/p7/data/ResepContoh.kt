package com.example.p7.data

import com.example.p7.data.jaringan.keKategori
import com.example.p7.data.jaringan.keResep
import com.example.p7.dto.kategoriAwal
import com.example.p7.dto.resepAwal

val daftarKategori = kategoriAwal.map { it.keKategori() }

val resepContoh = resepAwal.map { it.keResep() }
