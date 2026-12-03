package com.example.p9.data

import com.example.p9.data.jaringan.keKategori
import com.example.p9.data.jaringan.keResep
import com.example.p9.dto.kategoriAwal
import com.example.p9.dto.resepAwal

val daftarKategori = kategoriAwal.map { it.keKategori() }

val resepContoh = resepAwal.map { it.keResep() }
