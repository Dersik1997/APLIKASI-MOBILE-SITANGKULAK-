package com.example.sitangkulak.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.R
import com.example.sitangkulak.database.CartManager

class CartGridAdapter(
    private val onCartUpdated: () -> Unit
) : RecyclerView.Adapter<CartGridAdapter.CartViewHolder>() {

    // Menyimpan ID produk mana saja yang sedang dicentang pembeli
    val selectedIds = mutableSetOf<String>()

    init {
        // Default: Centang otomatis semua barang saat pertama kali buka keranjang
        CartManager.items.forEach { selectedIds.add(it.product.id) }
    }

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbSelect: CheckBox = view.findViewById(R.id.cbSelect)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
        val imgProduct: ImageView = view.findViewById(R.id.imgProductCart)
        val txtName: TextView = view.findViewById(R.id.txtProductNameCart)
        val txtPrice: TextView = view.findViewById(R.id.txtProductPriceCart)
        val txtQty: TextView = view.findViewById(R.id.txtQtyCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_buyer_cart_grid, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = CartManager.items[position]
        val product = cartItem.product

        holder.txtName.text = product.name
        holder.txtPrice.text = product.price
        holder.txtQty.text = "Jumlah pesanan: ${cartItem.quantity}"

        // Load Gambar Produk
        if (!product.imageUrl.isNullOrEmpty()) {
            try {
                holder.imgProduct.imageTintList = null
                holder.imgProduct.clearColorFilter()
                holder.imgProduct.setImageURI(Uri.parse(product.imageUrl))
            } catch (e: Exception) {
                holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
            }
        } else {
            holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
        }

        // Hindari error saat di-scroll dengan memutus listener sementara
        holder.cbSelect.setOnCheckedChangeListener(null)
        holder.cbSelect.isChecked = selectedIds.contains(product.id)

        // Logika saat Checkbox dicentang / dilepas
        holder.cbSelect.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedIds.add(product.id)
            } else {
                selectedIds.remove(product.id)
            }
            onCartUpdated() // Minta Activity menghitung ulang total harga
        }

        // Logika saat tombol Hapus (Tong Sampah) diklik
        holder.btnDelete.setOnClickListener {
            selectedIds.remove(product.id) // Hapus dari daftar centang
            CartManager.items.removeAt(position) // Hapus dari memori keranjang
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, CartManager.items.size)
            onCartUpdated() // Hitung ulang harga
        }
    }

    override fun getItemCount(): Int = CartManager.items.size
}