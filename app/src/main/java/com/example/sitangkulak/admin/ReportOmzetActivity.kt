package com.example.sitangkulak.admin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.sitangkulak.R
import com.example.sitangkulak.database.DatabaseHelper

class ReportOmzetActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_report_omzet)
        supportActionBar?.title = "Laporan Pendapatan"

        val txtRevenue = findViewById<TextView>(R.id.txtTotalRevenue)
        val txtCount = findViewById<TextView>(R.id.txtCountOrders)

        val dbHelper = DatabaseHelper(this)
        val completedOrders = dbHelper.getCompletedOrders()

        var sumOmzet = 0
        completedOrders.forEach { order ->
            // Parsing String "Rp 50.000" menjadi nominal Integer integer bersih
            val cleanValue = order.total.replace("Rp ", "").replace(".", "").replace(",", "").trim()
            try {
                sumOmzet += cleanValue.toInt()
            } catch (e: Exception) { e.printStackTrace() }
        }

        // Format kembali ke mata uang Rupiah
        val formattedRevenue = "Rp ${String.format("%,d", sumOmzet).replace(',', '.')}"

        txtRevenue.text = formattedRevenue
        txtCount.text = "${completedOrders.size} Transaksi Sukses"
    }
}