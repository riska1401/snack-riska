package com.example.ika_biskuat.model

data class UserModel(
    val id: Int? = null,
    val nama: String,
    val email: String,
    val password: String,
    val username: String? = ""
)

data class PupukModel(
    val id: Int? = null,
    val nama_pupuk: String,
    val kategori: String,
    val harga: Int,
    val stok: Int,
    val deskripsi: String? = ""
)

data class TransaksiModel(
    val id: Int? = null,
    val nama_pembeli: String,
    val nama_pupuk: String,
    val jumlah: Int,
    val total_harga: Int,
    val tanggal: String
)