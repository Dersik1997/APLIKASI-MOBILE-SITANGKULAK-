package com.example.sitangkulak.model

import com.example.sitangkulak.model.Product

// Pastikan file ini HANYA berisi data class ini saja, tidak boleh ada object CartManager di bawahnya!
data class CartItem(
    val product: Product,
    var quantity: Int = 1
)