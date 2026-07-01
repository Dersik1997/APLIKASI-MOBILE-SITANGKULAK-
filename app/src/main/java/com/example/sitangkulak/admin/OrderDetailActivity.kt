package com.example.sitangkulak.admin

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sitangkulak.R
import com.example.sitangkulak.database.DatabaseHelper

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var orderId: String = ""

    private lateinit var btnConfirm: Button
    private lateinit var btnMaps: Button
    private lateinit var txtOrderId: TextView
    private lateinit var txtOrderItem: TextView
    private lateinit var txtBuyerName: TextView
    private lateinit var txtAddress: TextView
    private lateinit var txtCurrentStatus: TextView
    private lateinit var txtPaymentMethod: TextView

    private var lat: Double = 0.0
    private var lng: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_order_detail)
        supportActionBar?.title = "Detail Transaksi"

        dbHelper = DatabaseHelper(this)

        btnConfirm = findViewById(R.id.btnConfirmOrder)
        btnMaps = findViewById(R.id.btnOpenMaps)
        txtOrderId = findViewById(R.id.txtOrderId)
        txtOrderItem = findViewById(R.id.txtOrderItem)
        txtBuyerName = findViewById(R.id.txtBuyerName)
        txtAddress = findViewById(R.id.txtBuyerAddress)
        txtCurrentStatus = findViewById(R.id.txtCurrentStatus)
        txtPaymentMethod = findViewById(R.id.txtPaymentMethod)

        orderId = intent.getStringExtra("ORDER_ID") ?: ""

        if (orderId.isNotEmpty()) {
            loadOrderData()
        }

        btnConfirm.setOnClickListener {
            val statusSekarang = txtCurrentStatus.text.toString()
            val statusBaru = when (statusSekarang) {
                "Menunggu Konfirmasi" -> "Diproses"
                "Diproses" -> "Dalam Perjalanan"
                "Dalam Perjalanan" -> "Selesai"
                else -> "Selesai"
            }

            val rowsAffected = dbHelper.updateOrderStatus(orderId, statusBaru)
            if (rowsAffected > 0) {
                Toast.makeText(this, "Status diperbarui!", Toast.LENGTH_SHORT).show()
                loadOrderData()
            }
        }

        btnMaps.setOnClickListener {
            val uri = Uri.parse("google.navigation:q=$lat,$lng")
            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            mapIntent.setPackage("com.google.android.apps.maps")
            startActivity(mapIntent)
        }
    }

    @SuppressLint("Range")
    private fun loadOrderData() {
        val cursor = dbHelper.getOrderById(orderId)
        if (cursor != null && cursor.moveToFirst()) {
            val status = cursor.getString(cursor.getColumnIndex(DatabaseHelper.Companion.KEY_ORDER_STATUS))
            lat = cursor.getDouble(cursor.getColumnIndex(DatabaseHelper.Companion.KEY_LAT))
            lng = cursor.getDouble(cursor.getColumnIndex(DatabaseHelper.Companion.KEY_LNG))

            txtOrderId.text = "ID Order: #${orderId.takeLast(10)}"
            txtOrderItem.text = cursor.getString(cursor.getColumnIndex(DatabaseHelper.Companion.KEY_ORDER_ITEMS))
            txtBuyerName.text = "Nama: " + cursor.getString(cursor.getColumnIndex(DatabaseHelper.Companion.KEY_BUYER_NAME))
            txtAddress.text = "Alamat: " + cursor.getString(cursor.getColumnIndex(DatabaseHelper.Companion.KEY_BUYER_ADDRESS))
            txtPaymentMethod.text = "Metode Pembayaran: " + cursor.getString(cursor.getColumnIndex(
                DatabaseHelper.Companion.KEY_PAYMENT_METHOD))
            txtCurrentStatus.text = status

            if (status == "Selesai") {
                btnConfirm.isEnabled = false
                btnConfirm.text = "Transaksi Selesai"
                btnConfirm.setBackgroundColor(Color.LTGRAY)
            } else {
                btnConfirm.isEnabled = true
                btnConfirm.text = when (status) {
                    "Menunggu Konfirmasi" -> "Konfirmasi & Kemas"
                    "Diproses" -> "Kirim Sekarang"
                    "Dalam Perjalanan" -> "Selesaikan Pesanan"
                    else -> "Update Status"
                }
            }
        }
        cursor?.close()
    }
}