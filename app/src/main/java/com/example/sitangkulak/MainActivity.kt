package com.example.sitangkulak

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var productList: MutableList<Product>
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Sembunyikan ActionBar untuk tampilan modern
        supportActionBar?.hide()

        // 1. Inisialisasi Firebase (Gunakan URL Singapore kamu)
        database = FirebaseDatabase.getInstance("https://si-tangkulak-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("products")

        // 2. Setup Data
        productList = mutableListOf()
        adapter = ProductAdapter(productList)

        // 3. Konfigurasi RecyclerView Vertical (Menambah ke bawah)
        val rvProducts = findViewById<RecyclerView>(R.id.rvProducts)
        rvProducts.layoutManager = LinearLayoutManager(this) // Default adalah Vertical
        rvProducts.adapter = adapter

        fetchDataFromFirebase()

        // 4. Komponen UI & Navigasi
        val bannerImage = findViewById<ImageView>(R.id.bannerImage)
        val btnNavHome = findViewById<ImageView>(R.id.btnNavHome)
        val btnNavCart = findViewById<ImageView>(R.id.btnNavCart)

        // 5. Fitur Tersembunyi Admin (Long Click Banner)
        bannerImage.setOnLongClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            Toast.makeText(this, "Masuk ke Mode Pengelola", Toast.LENGTH_SHORT).show()
            true
        }

        btnNavHome.setOnClickListener {
            Toast.makeText(this, "Halaman Utama", Toast.LENGTH_SHORT).show()
        }

        btnNavCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun fetchDataFromFirebase() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                productList.clear()
                for (productSnapshot in snapshot.children) {
                    val product = productSnapshot.getValue(Product::class.java)
                    if (product != null) {
                        productList.add(product)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Gagal memuat: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}