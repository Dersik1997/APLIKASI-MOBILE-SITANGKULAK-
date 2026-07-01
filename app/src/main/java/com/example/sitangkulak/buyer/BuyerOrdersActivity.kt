package com.example.sitangkulak.buyer

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.R
import com.example.sitangkulak.adapter.BuyerOrderAdapter
import com.example.sitangkulak.database.DatabaseHelper

class BuyerOrdersActivity : AppCompatActivity() {

    // Deklarasi variabel
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvBuyerOrders: RecyclerView
    private lateinit var orderAdapter: BuyerOrderAdapter
    private lateinit var layoutEmptyOrder: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Memanggil desain XML riwayat pesanan
        setContentView(R.layout.activity_buyer_order_history)

        // 1. Sembunyikan Action Bar / Header hijau bawaan Android
        supportActionBar?.hide()

        // 2. Aktifkan tombol kembali (Back)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish() // Menutup halaman riwayat
        }

        // 3. Hubungkan komponen dari XML ke Kotlin
        rvBuyerOrders = findViewById(R.id.rvBuyerOrders)
        // Pastikan id layoutEmptyOrder ada di XML kamu, jika error merah berarti id-nya beda/belum terpasang di XML
        layoutEmptyOrder = findViewById(R.id.layoutEmptyOrder)

        rvBuyerOrders.layoutManager = LinearLayoutManager(this)

        // 4. Panggil Database
        dbHelper = DatabaseHelper(this)

        // MENGGUNAKAN FUNGSI YANG BENAR: getAllBuyerOrders()
        val orderList = dbHelper.getAllBuyerOrders()

        // 5. Logika Pintar: Cek apakah pesanan kosong atau ada isinya
        if (orderList.isEmpty()) {
            // Jika kosong: Tampilkan ilustrasi kosong, sembunyikan daftar
            layoutEmptyOrder.visibility = View.VISIBLE
            rvBuyerOrders.visibility = View.GONE
        } else {
            // Jika ada pesanan: Sembunyikan ilustrasi kosong, tampilkan daftar pesanan
            layoutEmptyOrder.visibility = View.GONE
            rvBuyerOrders.visibility = View.VISIBLE

            // Masukkan data dari database ke dalam Adapter lalu tampilkan ke layar
            orderAdapter = BuyerOrderAdapter(orderList)
            rvBuyerOrders.adapter = orderAdapter
        }
    }
}