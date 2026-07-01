package com.example.sitangkulak.admin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.R
import com.example.sitangkulak.adapter.OrderAdapter
import com.example.sitangkulak.database.DatabaseHelper

class OrderArchiveActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_order_archive)
        supportActionBar?.title = "Arsip Penjualan"

        val dbHelper = DatabaseHelper(this)
        val rvArchive = findViewById<RecyclerView>(R.id.rvArchiveList)
        rvArchive.layoutManager = LinearLayoutManager(this)

        // Memuat riwayat dari fungsi khusus getCompletedOrders
        val completedList = dbHelper.getCompletedOrders()
        rvArchive.adapter = OrderAdapter(completedList)
    }
}