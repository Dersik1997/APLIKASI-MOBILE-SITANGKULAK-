package com.example.sitangkulak.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.R
import com.example.sitangkulak.adapter.ProductAdminAdapter
import com.example.sitangkulak.database.DatabaseHelper
import com.example.sitangkulak.model.Product

class ManageProductsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var productList: MutableList<Product>
    private lateinit var adapter: ProductAdminAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_manage_products)

        supportActionBar?.title = "Kelola Produk"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        dbHelper = DatabaseHelper(this)
        productList = mutableListOf()
        adapter = ProductAdminAdapter(productList)

        // Pengecekan aman agar tidak crash jika ID RecyclerView berbeda di XML kamu
        val rvManageProducts = findViewById<RecyclerView>(R.id.rvManageProducts)
        if (rvManageProducts != null) {
            rvManageProducts.layoutManager = LinearLayoutManager(this)
            rvManageProducts.adapter = adapter
            loadDataFromSQLite()
        } else {
            // Jika crash karena ID XML, pesan ini akan muncul
            Toast.makeText(this, "Gagal memuat halaman: ID 'rvManageProducts' tidak ditemukan di XML Anda!", Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // Hanya memuat data jika RecyclerView berhasil diinisialisasi
        if (findViewById<RecyclerView>(R.id.rvManageProducts) != null) {
            loadDataFromSQLite()
        }
    }

    private fun loadDataFromSQLite() {
        try {
            productList.clear()
            val data = dbHelper.getAllProducts()

            if (data.isNotEmpty()) {
                productList.addAll(data)
            } else {
                Toast.makeText(this, "Belum ada produk yang dipasok.", Toast.LENGTH_SHORT).show()
            }
            adapter.notifyDataSetChanged()
        } catch (e: Exception) {
            // Jika ada kolom SQLite yang bentrok/kurang, akan tertangkap di sini
            Toast.makeText(this, "Error Database: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}