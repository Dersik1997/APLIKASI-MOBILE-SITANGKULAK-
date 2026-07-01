package com.example.sitangkulak.buyer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.LoginActivity
import com.example.sitangkulak.R
import com.example.sitangkulak.adapter.ProductAdapter
import com.example.sitangkulak.database.CartManager
import com.example.sitangkulak.database.DatabaseHelper
import com.example.sitangkulak.model.Product

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var productList: MutableList<Product>
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_main)
        supportActionBar?.hide()

        // Menarik data keranjang persisten dari SQLite saat aplikasi baru dibuka
        CartManager.loadCartFromDatabase(this)

        dbHelper = DatabaseHelper(this)
        productList = mutableListOf()
        adapter = ProductAdapter(productList)

        val rvProducts = findViewById<RecyclerView>(R.id.rvProducts)
        rvProducts.layoutManager = GridLayoutManager(this, 2)
        rvProducts.adapter = adapter

        fetchDataFromSQLite()

        val bannerImage = findViewById<ImageView>(R.id.bannerImage)
        val btnTopCart = findViewById<FrameLayout>(R.id.btnTopCart)
        val navBeranda = findViewById<LinearLayout>(R.id.navBeranda)
        val navPesanan = findViewById<LinearLayout>(R.id.navPesanan)
        val navAkun = findViewById<LinearLayout>(R.id.navAkun)

        // Fitur Tersembunyi Admin (Tahan gambar banner agak lama untuk login)
        bannerImage.setOnLongClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            Toast.makeText(this, "Masuk ke Mode Pengelola", Toast.LENGTH_SHORT).show()
            true
        }

        // Buka Halaman Keranjang
        btnTopCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Menu Beranda (Navigasi Bawah)
        navBeranda.setOnClickListener {
            Toast.makeText(this, "Kamu sudah di Beranda", Toast.LENGTH_SHORT).show()
        }

        // Menu Pesanan Saya (Mengarah ke file BuyerOrdersActivity yang sudah kita buat)
        navPesanan.setOnClickListener {
            startActivity(Intent(this, BuyerOrdersActivity::class.java))
        }

        // Menu Akun / Profil (Navigasi Bawah)
        // Menu Akun / Profil (Navigasi Bawah)
        navAkun.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh etalase & lencana keranjang setiap kali kembali ke Beranda
        fetchDataFromSQLite()
        updateCartBadge()
    }

    private fun updateCartBadge() {
        val txtCartCountBadge = findViewById<TextView>(R.id.txtCartCountBadge)
        val cardCartBadge = findViewById<View>(R.id.cardCartBadge)

        // Membaca ukuran barang dari keranjang
        val cartSize = CartManager.items.size

        if (cartSize > 0) {
            txtCartCountBadge.text = cartSize.toString()
            cardCartBadge.visibility = View.VISIBLE
        } else {
            cardCartBadge.visibility = View.GONE
        }
    }

    private fun fetchDataFromSQLite() {
        productList.clear()
        val localData = dbHelper.getAllProducts()

        if (localData.isNotEmpty()) {
            productList.addAll(localData)
        } else {
            // Hilangkan komentar di bawah jika ingin memunculkan peringatan saat etalase kosong
            // Toast.makeText(this, "Belum ada produk di etalase.", Toast.LENGTH_SHORT).show()
        }
        adapter.notifyDataSetChanged()
    }
}