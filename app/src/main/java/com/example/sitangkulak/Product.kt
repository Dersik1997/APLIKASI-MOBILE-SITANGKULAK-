package com.example.sitangkulak

/**
 * Model data untuk produk sayuran.
 * Menampung informasi produk dan identitas petani pengirim.
 * Ditambahkan variabel 'stock' agar sinkron dengan UI terbaru.
 */
data class Product(
    val id: String = "",
    val name: String = "",
    val price: String = "",
    val stock: String = "0", // Tambahkan ini agar tidak error lagi
    val imageRes: Int = 0,
    val farmerName: String = "Muhammad Ridwan",
    val location: String = "",
    val coordinates: String = "",
    val imageUrl: String = ""
)