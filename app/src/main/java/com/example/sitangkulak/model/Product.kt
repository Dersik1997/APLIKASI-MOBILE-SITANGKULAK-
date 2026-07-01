package com.example.sitangkulak.model

data class Product(
    val id: String = "",
    val name: String = "",
    val price: String = "",
    val stock: String = "",
    val farmerName: String = "",
    val location: String = "",
    val description: String = "", // 1. Tambahan wadah deskripsi produk
    val coordinates: String = "",
    val imageRes: Int = 0,
    val imageUrl: String = ""
)