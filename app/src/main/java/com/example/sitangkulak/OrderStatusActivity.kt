package com.example.sitangkulak

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class OrderStatusActivity : AppCompatActivity() {

    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_status)
        supportActionBar?.hide()

        // Inisialisasi View
        val txtStatusTitle = findViewById<TextView>(R.id.txtStatusTitle)
        val txtStatusDesc = findViewById<TextView>(R.id.txtStatusDesc)
        val txtFarmerName = findViewById<TextView>(R.id.txtFarmerName)
        val txtFarmerPhone = findViewById<TextView>(R.id.txtFarmerPhone)
        val txtOrderItems = findViewById<TextView>(R.id.txtOrderItems)
        val txtPaymentMethod = findViewById<TextView>(R.id.txtPaymentMethod)
        val txtOrderPrice = findViewById<TextView>(R.id.txtOrderPrice)
        val txtOrderAddress = findViewById<TextView>(R.id.txtOrderAddress)
        val btnCallFarmer = findViewById<ImageButton>(R.id.btnCallFarmer)
        val imgStatusIcon = findViewById<ImageView>(R.id.imgStatusIcon)

        val orderId = intent.getStringExtra("ORDER_ID") ?: ""
        dbRef = FirebaseDatabase.getInstance().getReference("orders").child(orderId)

        // Listen otomatis
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val status = snapshot.child("status").value.toString()
                    val items = snapshot.child("itemsSummary").value.toString() // String rincian item
                    val price = snapshot.child("totalPrice").value.toString()
                    val method = snapshot.child("paymentMethod").value.toString()
                    val address = snapshot.child("buyerAddress").value.toString()

                    val farmerName = snapshot.child("farmerName").value?.toString() ?: "Menunggu Petani"
                    val farmerPhone = snapshot.child("farmerPhone").value?.toString() ?: "-"

                    // Update UI Rincian
                    txtOrderItems.text = items
                    txtOrderPrice.text = price
                    txtPaymentMethod.text = method
                    txtOrderAddress.text = address

                    // Update UI Petani
                    txtFarmerName.text = farmerName
                    txtFarmerPhone.text = farmerPhone
                    txtStatusTitle.text = status

                    // Logika Warna & Icon Status
                    when (status) {
                        "Menunggu Konfirmasi" -> {
                            txtStatusDesc.text = "Petani sedang mengecek pesanan Anda."
                            imgStatusIcon.setImageResource(android.R.drawable.ic_dialog_alert)
                        }
                        "Diproses" -> {
                            txtStatusDesc.text = "Sayur sedang dikemas dengan rapi."
                            txtStatusTitle.setTextColor(Color.parseColor("#1B5E20"))
                            imgStatusIcon.setImageResource(android.R.drawable.ic_dialog_info)
                        }
                        "Dalam Perjalanan" -> {
                            txtStatusDesc.text = "Petani sedang di jalan menuju lokasi Anda."
                            txtStatusTitle.setTextColor(Color.parseColor("#E64A19"))
                            imgStatusIcon.setImageResource(android.R.drawable.ic_menu_directions)
                        }
                        "Selesai" -> {
                            txtStatusDesc.text = "Pesanan telah diterima. Terima kasih!"
                            txtStatusTitle.setTextColor(Color.BLUE)
                            imgStatusIcon.setImageResource(android.R.drawable.checkbox_on_background)
                        }
                    }

                    btnCallFarmer.setOnClickListener {
                        if (farmerPhone != "-") {
                            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$farmerPhone")))
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}