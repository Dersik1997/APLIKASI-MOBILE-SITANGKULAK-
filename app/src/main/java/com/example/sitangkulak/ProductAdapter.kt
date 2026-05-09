package com.example.sitangkulak

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class ProductAdapter(private val productList: List<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // Inisialisasi ID sesuai dengan layout item_product.xml yang modern & rapi
        val imgProduct: ImageView = view.findViewById(R.id.imgProduct)
        val txtName: TextView = view.findViewById(R.id.txtProductName)
        val txtPrice: TextView = view.findViewById(R.id.txtProductPrice)
        val txtFarmerName: TextView = view.findViewById(R.id.txtFarmerName)
        val txtFarmerAddress: TextView = view.findViewById(R.id.txtFarmerAddress)
        val txtStock: TextView = view.findViewById(R.id.txtStock)
        val btnViewMap: ImageButton = view.findViewById(R.id.btnViewMap)
        val btnBuy: MaterialButton = view.findViewById(R.id.btnBuy)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        // Memastikan menggunakan layout item_product yang sudah diperbarui (tanpa bintang & ada stok)
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        val context = holder.itemView.context

        // Mapping data produk ke komponen UI
        holder.txtName.text = product.name
        holder.txtPrice.text = product.price

        // Menampilkan stok dengan format transparan (Sesuai model Product.kt)
        holder.txtStock.text = "Tersedia ${product.stock} kg"

        holder.txtFarmerName.text = product.farmerName
        holder.txtFarmerAddress.text = product.location

        // Load gambar (Menggunakan resource lokal atau placeholder)
        if (product.imageRes != 0) {
            holder.imgProduct.setImageResource(product.imageRes)
        } else {
            holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
        }

        // Logika Tombol Beli: Menambahkan ke sistem keranjang
        holder.btnBuy.setOnClickListener {
            CartManager.addProduct(product)
            Toast.makeText(context, "${product.name} masuk keranjang", Toast.LENGTH_SHORT).show()
        }

        // Logika Lihat Peta: Mengarahkan petani langsung ke lokasi koordinat/alamat
        holder.btnViewMap.setOnClickListener {
            // Menggunakan koordinat jika tersedia, jika tidak menggunakan pencarian alamat
            val locationQuery = if (product.coordinates.isNotEmpty()) {
                "google.navigation:q=${product.coordinates}"
            } else {
                "geo:0,0?q=${Uri.encode(product.location)}"
            }

            val gmmIntentUri = Uri.parse(locationQuery)
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            // Verifikasi ketersediaan aplikasi Google Maps
            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                // Fallback ke browser jika aplikasi Maps tidak ada
                val webIntent = Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(product.location)}"))
                context.startActivity(webIntent)
            }
        }
    }

    override fun getItemCount(): Int = productList.size
}