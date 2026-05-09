package com.example.sitangkulak

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class OrderListActivity : AppCompatActivity() {

    private lateinit var dbRef: DatabaseReference
    private var orderId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_list)
        supportActionBar?.hide()

        // Inisialisasi View dengan ID yang benar dari XML
        val btnConfirm = findViewById<Button>(R.id.btnConfirmOrder)
        val btnMaps = findViewById<Button>(R.id.btnOpenMaps)
        val txtOrderId = findViewById<TextView>(R.id.txtOrderId)
        val txtOrderItem = findViewById<TextView>(R.id.txtOrderItem)
        val txtBuyerName = findViewById<TextView>(R.id.txtBuyerName)
        val txtAddress = findViewById<TextView>(R.id.txtBuyerAddress)
        val txtCurrentStatus = findViewById<TextView>(R.id.txtCurrentStatus)
        val txtPaymentMethod = findViewById<TextView>(R.id.txtPaymentMethod)

        // Ambil data ID dari Intent atau gunakan dummy untuk testing
        orderId = intent.getStringExtra("ORDER_ID") ?: ""
        if (orderId!!.isNotEmpty()) {
            dbRef = FirebaseDatabase.getInstance().getReference("orders").child(orderId!!)

            // Monitor status secara Real-time
            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val status = snapshot.child("status").value.toString()
                        val lat = snapshot.child("latitude").value as? Double ?: 0.0
                        val lng = snapshot.child("longitude").value as? Double ?: 0.0

                        // Update tampilan rincian
                        txtOrderId.text = "ID: #${snapshot.child("orderId").value}"
                        txtOrderItem.text = snapshot.child("itemsSummary").value.toString()
                        txtBuyerName.text = snapshot.child("buyerName").value.toString()
                        txtAddress.text = snapshot.child("buyerAddress").value.toString()
                        txtPaymentMethod.text = snapshot.child("paymentMethod").value.toString()
                        txtCurrentStatus.text = status

                        // LOGIKA ABU-ABU: Jika status sudah Selesai
                        if (status == "Selesai") {
                            btnConfirm.isEnabled = false
                            btnMaps.isEnabled = false
                            btnConfirm.text = "Transaksi Selesai"

                            // Visual Abu-abu
                            btnConfirm.setBackgroundColor(Color.LTGRAY)
                            btnConfirm.setTextColor(Color.DKGRAY)
                        } else {
                            btnConfirm.isEnabled = true
                            btnConfirm.text = when (status) {
                                "Menunggu Konfirmasi" -> "Konfirmasi & Proses"
                                "Diproses" -> "Kirim Sekarang"
                                "Dalam Perjalanan" -> "Selesaikan Pesanan"
                                else -> "Update Status"
                            }
                        }

                        btnMaps.setOnClickListener {
                            val uri = Uri.parse("google.navigation:q=$lat,$lng")
                            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                            mapIntent.setPackage("com.google.android.apps.maps")
                            startActivity(mapIntent)
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }

        btnConfirm.setOnClickListener {
            val statusSekarang = txtCurrentStatus.text.toString()
            val statusBaru = when (statusSekarang) {
                "Menunggu Konfirmasi" -> "Diproses"
                "Diproses" -> "Dalam Perjalanan"
                "Dalam Perjalanan" -> "Selesai"
                else -> "Selesai"
            }
            dbRef.child("status").setValue(statusBaru)
        }
    }
}