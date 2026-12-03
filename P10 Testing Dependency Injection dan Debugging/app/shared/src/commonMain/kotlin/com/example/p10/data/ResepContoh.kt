package com.example.p10.data

import com.example.p10.data.jaringan.keKategori
import com.example.p10.data.jaringan.keResep
import com.example.p10.dto.kategoriAwal
import com.example.p10.dto.resepAwal

val daftarKategori = kategoriAwal.map { it.keKategori() }

val resepContoh = resepAwal.map { it.keResep() }
