package com.example.sitangkulak.database

import android.content.Context
import com.example.sitangkulak.database.DatabaseHelper
import com.example.sitangkulak.model.CartItem

object CartManager {
    var items = mutableListOf<CartItem>()

    // Dipanggil saat aplikasi pertama kali dibuka
    fun loadCartFromDatabase(context: Context) {
        val db = DatabaseHelper(context)
        items = db.getSavedCart()
    }

    // INI DIA FUNGSI YANG DICARI CART ACTIVITY
    fun saveCartToDatabase(context: Context) {
        val db = DatabaseHelper(context)
        db.syncCart(items)
    }

    fun clearCart() {
        items.clear()
    }
}