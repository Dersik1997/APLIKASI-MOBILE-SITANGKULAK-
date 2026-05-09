package com.example.sitangkulak

/**
 * Model data untuk item yang dimasukkan ke dalam keranjang belanja.
 * Menampung objek [Product] dan jumlah (quantity) yang dipesan.
 */
data class CartItem(
    val product: Product,
    var quantity: Int
)

/**
 * Manager untuk mengelola operasional keranjang belanja di seluruh aplikasi.
 * Menggunakan pola Singleton (object) agar data tetap konsisten saat berpindah Activity.
 */
object CartManager {
    // Daftar item yang ada di keranjang
    val items = mutableListOf<CartItem>()

    /**
     * Menambahkan produk ke dalam keranjang.
     * Jika produk sudah ada, maka jumlahnya akan ditambah (+1).
     * Jika produk belum ada, maka akan dibuat item keranjang baru.
     */
    fun addProduct(product: Product) {
        val existingItem = items.find { it.product.name == product.name }

        if (existingItem != null) {
            // Jika produk sudah ada di keranjang, tambah jumlahnya
            existingItem.quantity++
        } else {
            // Jika produk baru, masukkan ke daftar dengan jumlah awal 1
            items.add(CartItem(product, 1))
        }
    }

    /**
     * Mengosongkan seluruh isi keranjang setelah transaksi berhasil.
     */
    fun clearCart() {
        items.clear()
    }
}