package com.example.sitangkulak.admin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.R
import com.example.sitangkulak.adapter.OrderAdapter
import com.example.sitangkulak.database.DatabaseHelper

class OrderListActivity : AppCompatActivity() {

    private lateinit var rvOrders: RecyclerView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_order_list)
        supportActionBar?.title = "Pesanan Baru"

        dbHelper = DatabaseHelper(this)
        rvOrders = findViewById(R.id.rvOrdersList)
        rvOrders.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        // Refresh daftar data otomatis saat kembali dari halaman detail
        val activeOrders = dbHelper.getActiveOrders()
        rvOrders.adapter = OrderAdapter(activeOrders)
    }
}