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
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.admin.AddProductActivity
import com.example.sitangkulak.R
import com.example.sitangkulak.database.DatabaseHelper
import com.example.sitangkulak.model.Product

class ProductAdminAdapter(private val productList: MutableList<Product>) :
    RecyclerView.Adapter<ProductAdminAdapter.AdminViewHolder>() {

    class AdminViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // Menghubungkan langsung ke ID spesifik Admin tanpa nullable agar pasti presisi
        val imgProduct: ImageView = view.findViewById(R.id.imgProductAdmin)
        val txtName: TextView = view.findViewById(R.id.txtProductNameAdmin)
        val txtPrice: TextView = view.findViewById(R.id.txtProductPriceAdmin)
        val txtStock: TextView = view.findViewById(R.id.txtStockAdmin)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEditAdmin)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteAdmin)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_product, parent, false)
        return AdminViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        val product = productList[position]
        val context = holder.itemView.context

        // Memasukkan data dari database ke UI secara pas
        holder.txtName.text = product.name
        holder.txtPrice.text = product.price
        holder.txtStock.text = "Stok: ${product.stock} kg"

        // Memuat gambar galeri secara bersih tanpa filter abu-abu
        if (!product.imageUrl.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(product.imageUrl)
                holder.imgProduct.imageTintList = null
                holder.imgProduct.clearColorFilter()
                holder.imgProduct.setImageURI(uri)
            } catch (e: Exception) {
                holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
            }
        } else if (product.imageRes != 0) {
            holder.imgProduct.imageTintList = null
            holder.imgProduct.clearColorFilter()
            holder.imgProduct.setImageResource(product.imageRes)
        } else {
            holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
        }

        // Aksi Tombol Hapus Data
        holder.btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Produk")
                .setMessage("Apakah Anda yakin ingin menghapus ${product.name}?")
                .setPositiveButton("Hapus") { _, _ ->
                    try {
                        val dbHelper = DatabaseHelper(context)
                        val deletedRows = dbHelper.deleteProduct(product.id)

                        if (deletedRows > 0) {
                            productList.removeAt(position)
                            notifyItemRemoved(position)
                            notifyItemRangeChanged(position, productList.size)
                            Toast.makeText(context, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Gagal menghapus data", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error database saat menghapus", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // Aksi Tombol Edit Data (Membuka AddProductActivity membawa data lengkap)
        holder.btnEdit.setOnClickListener {
            val intent = Intent(context, AddProductActivity::class.java)
            intent.putExtra("EXTRA_ID", product.id)
            intent.putExtra("EXTRA_NAME", product.name)
            intent.putExtra("EXTRA_PRICE", product.price)
            intent.putExtra("EXTRA_STOCK", product.stock)
            intent.putExtra("EXTRA_LOCATION", product.location)
            intent.putExtra("EXTRA_IMAGE_URL", product.imageUrl)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = productList.size
}