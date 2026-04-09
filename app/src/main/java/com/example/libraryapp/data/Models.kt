package com.example.libraryapp.data

data class Buku(
    val id: Int = 0,
    val judul: String,
    val pengarang: String,
    val isbn: String,
    val tahun: Int,
    val stok: Int = 1
)

data class Anggota(
    val id: Int = 0,
    val nama: String,
    val email: String,
    val noHp: String,
    val tglDaftar: String = ""
)

data class PeminjamanDetail(
    val id: Int,
    val judul: String,
    val pengarang: String,
    val namaAnggota: String,
    val tglPinjam: String,
    val hariPinjam: Int
)

data class DashboardStats(
    val totalBuku: Int,
    val totalAnggota: Int,
    val sedangPinjam: Int,
    val totalStok: Int
)

data class BukuPopuler(
    val judul: String,
    val frekuensi: Int
)
