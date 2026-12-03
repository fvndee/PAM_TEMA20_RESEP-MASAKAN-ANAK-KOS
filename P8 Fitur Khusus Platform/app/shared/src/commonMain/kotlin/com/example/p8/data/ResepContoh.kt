package com.example.p8.data

import com.example.p8.data.jaringan.keKategori
import com.example.p8.data.jaringan.keResep
import com.example.p8.dto.kategoriAwal
import com.example.p8.dto.resepAwal

val daftarKategori = kategoriAwal.map { it.keKategori() }

val resepContoh = resepAwal.map { it.keResep() }
