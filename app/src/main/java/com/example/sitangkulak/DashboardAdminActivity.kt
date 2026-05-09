package com.example.sitangkulak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class DashboardAdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_admin)

        // Menyembunyikan ActionBar agar desain lebih bersih
        supportActionBar?.hide()

        val cardSupply: CardView = findViewById(R.id.cardSupply)
        val cardOrders: CardView = findViewById(R.id.cardOrders)
        val btnLogout: Button = findViewById(R.id.btnLogout)

        // Menu 1: Pasok Sayur (Membuka Form Tambah Produk dengan Input Gambar)
        cardSupply.setOnClickListener {
            val intent = Intent(this, AddProductActivity::class.java)
            startActivity(intent)
        }

        // Menu 2: Pesanan Baru (Membuka Daftar Pesanan untuk Konfirmasi Petani)
        cardOrders.setOnClickListener {
            val intent = Intent(this, OrderListActivity::class.java)
            startActivity(intent)
        }

        // Logout: Kembali ke Katalog Publik dan menghapus history activity
        btnLogout.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}