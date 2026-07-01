package com.example.sitangkulak.adapter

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
import com.example.sitangkulak.buyer.DetailProductActivity
import com.example.sitangkulak.R
import com.example.sitangkulak.database.CartManager
import com.example.sitangkulak.model.CartItem
import com.example.sitangkulak.model.Product
import com.google.android.material.button.MaterialButton

class ProductAdapter(private val productList: List<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.imgProduct)
        val txtName: TextView = view.findViewById(R.id.txtProductName)
        val txtPrice: TextView = view.findViewById(R.id.txtProductPrice)
        val txtFarmerName: TextView = view.findViewById(R.id.txtFarmerName)
        val txtFarmerAddress: TextView = view.findViewById(R.id.txtFarmerAddress)
        val txtStock: TextView = view.findViewById(R.id.txtStock)
        val btnViewMap: ImageButton? = view.findViewById(R.id.btnViewMap)
        val btnBuy: MaterialButton = view.findViewById(R.id.btnBuy)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_buyer_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        val context = holder.itemView.context

        holder.txtName.text = product.name
        holder.txtPrice.text = product.price
        holder.txtStock.text = "Sisa ${product.stock}"
        holder.txtFarmerName.text = product.farmerName
        holder.txtFarmerAddress.text = product.location

        if (!product.imageUrl.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(product.imageUrl)
                holder.imgProduct.setImageURI(uri)
            } catch (e: Exception) {
                holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
            }
        } else if (product.imageRes != 0) {
            holder.imgProduct.setImageResource(product.imageRes)
        } else {
            holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailProductActivity::class.java)
            intent.putExtra("EXTRA_ID", product.id)
            intent.putExtra("EXTRA_NAME", product.name)
            intent.putExtra("EXTRA_PRICE", product.price)
            intent.putExtra("EXTRA_STOCK", product.stock)
            intent.putExtra("EXTRA_FARMER", product.farmerName)
            intent.putExtra("EXTRA_LOCATION", product.location)
            intent.putExtra("EXTRA_IMAGE_URL", product.imageUrl)

            // JALUR PIPA PENYELAMAT: Kirim deskripsi asli produk ke halaman detail
            intent.putExtra("EXTRA_DESC", product.description)

            context.startActivity(intent)
        }

        holder.btnBuy.setOnClickListener {
            val existingItem = CartManager.items.find { it.product.id == product.id }
            if (existingItem != null) {
                existingItem.quantity += 1
            } else {
                CartManager.items.add(CartItem(product, 1))
            }
            Toast.makeText(context, "${product.name} masuk keranjang", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = productList.size
}