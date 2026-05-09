package com.example.sitangkulak

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

class ProductAdminAdapter(private val productList: MutableList<Product>) :
    RecyclerView.Adapter<ProductAdminAdapter.AdminViewHolder>() {

    class AdminViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // Menggunakan ID sesuai dengan layout item_product_admin.xml
        val imgProduct: ImageView = view.findViewById(R.id.imgAdminProduct)
        val txtName: TextView = view.findViewById(R.id.txtAdminProductName)
        val txtPrice: TextView = view.findViewById(R.id.txtAdminProductPrice)
        val txtStock: TextView = view.findViewById(R.id.txtAdminProductStock)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        // Memanggil layout khusus admin yang sudah kita buat sebelumnya
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product_admin, parent, false)
        return AdminViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        val product = productList[position]
        val context = holder.itemView.context

        holder.txtName.text = product.name
        holder.txtPrice.text = product.price
        holder.txtStock.text = "Stok: ${product.stock} kg"

        // Menampilkan gambar produk
        if (product.imageRes != 0) {
            holder.imgProduct.setImageResource(product.imageRes)
        } else {
            holder.imgProduct.setImageResource(R.drawable.logo_tangkulak)
        }

        // Logika EDIT: Membuka kembali AddProductActivity untuk mengatur ulang stok/data
        holder.btnEdit.setOnClickListener {
            val intent = Intent(context, AddProductActivity::class.java)
            intent.putExtra("PRODUCT_ID", product.id)
            intent.putExtra("IS_EDIT", true)
            context.startActivity(intent)
        }

        // Logika HAPUS: Konfirmasi penghapusan data dari Firebase
        holder.btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Produk")
                .setMessage("Apakah Anda yakin ingin menghapus ${product.name}?")
                .setPositiveButton("Hapus") { _, _ ->
                    val dbRef = FirebaseDatabase.getInstance("https://si-tangkulak-default-rtdb.asia-southeast1.firebasedatabase.app/")
                        .getReference("products").child(product.id)

                    dbRef.removeValue().addOnSuccessListener {
                        Toast.makeText(context, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun getItemCount(): Int = productList.size
}