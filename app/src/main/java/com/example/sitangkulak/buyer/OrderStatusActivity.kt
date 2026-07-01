package com.example.sitangkulak.buyer

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sitangkulak.R
import com.example.sitangkulak.database.DatabaseHelper

class OrderStatusActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    @SuppressLint("Range")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_order_status)
        supportActionBar?.title = "Lacak Pesanan"

        dbHelper = DatabaseHelper(this)

        val txtOrderId = findViewById<TextView>(R.id.txtStatusOrderId)
        val txtCurrent = findViewById<TextView>(R.id.txtStatusCurrent)
        val txtItems = findViewById<TextView>(R.id.txtStatusItems)
        val txtTotal = findViewById<TextView>(R.id.txtStatusTotal)
        val btnBack = findViewById<Button>(R.id.btnBackToHome)

        // Mengambil ID Order yang dikirim dari halaman Keranjang atau Riwayat
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""

        if (orderId.isEmpty()) {
            Toast.makeText(this, "Pesanan tidak ditemukan!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Cari data pesanan di Database SQLite
        val cursor = dbHelper.getOrderById(orderId)
        if (cursor != null && cursor.moveToFirst()) {
            val status = cursor.getString(cursor.getColumnIndex(DatabaseHelper.KEY_ORDER_STATUS))

            txtOrderId.text = "ID Pesanan: #${orderId.takeLast(10)}"
            txtItems.text = cursor.getString(cursor.getColumnIndex(DatabaseHelper.KEY_ORDER_ITEMS))
            txtTotal.text = cursor.getString(cursor.getColumnIndex(DatabaseHelper.KEY_ORDER_TOTAL))
            txtCurrent.text = "Status: $status"

            // Logika Pewarnaan Status Dinamis (Biar Keren)
            when (status) {
                "Menunggu Konfirmasi" -> txtCurrent.setTextColor(Color.parseColor("#D32F2F")) // Merah
                "Diproses" -> txtCurrent.setTextColor(Color.parseColor("#1976D2")) // Biru
                "Dalam Perjalanan" -> txtCurrent.setTextColor(Color.parseColor("#F57C00")) // Orange
                "Selesai" -> txtCurrent.setTextColor(Color.parseColor("#388E3C")) // Hijau
            }
        } else {
            Toast.makeText(this, "Gagal memuat data pesanan.", Toast.LENGTH_SHORT).show()
        }
        cursor?.close()

        // Tombol Kembali
        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            // Memastikan kembali ke beranda tanpa menumpuk layar (Clear Top)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }
}