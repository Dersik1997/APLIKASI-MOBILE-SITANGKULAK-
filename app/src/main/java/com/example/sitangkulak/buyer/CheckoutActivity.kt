package com.example.sitangkulak.buyer

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.sitangkulak.R
import com.example.sitangkulak.database.CartManager
import com.example.sitangkulak.database.DatabaseHelper

class CheckoutActivity : AppCompatActivity() {

    private var selectedLat: Double? = null
    private var selectedLng: Double? = null
    private lateinit var dbHelper: DatabaseHelper

    private var itemsSummary: String = ""
    private var totalPrice: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_checkout)
        supportActionBar?.title = "Pengiriman"

        dbHelper = DatabaseHelper(this)

        // Menerima data dari CartActivity
        itemsSummary = intent.getStringExtra("EXTRA_SUMMARY") ?: ""
        totalPrice = intent.getStringExtra("EXTRA_TOTAL") ?: ""

        val etBuyerName = findViewById<EditText>(R.id.etBuyerName)
        val etBuyerPhone = findViewById<EditText>(R.id.etBuyerPhone)
        val etBuyerAddress = findViewById<EditText>(R.id.etBuyerAddress)
        val btnSelectLocation = findViewById<CardView>(R.id.btnSelectLocation)
        val txtLocationStatus = findViewById<TextView>(R.id.txtLocationStatus)
        val rgPayment = findViewById<RadioGroup>(R.id.rgPayment)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)

        btnSelectLocation.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:0,0?q=Sukabumi")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            // Simulasi titik lokasi diambil
            selectedLat = -6.9211
            selectedLng = 106.9266

            txtLocationStatus.text = "Lokasi Pengiriman Ditandai ✓"
            txtLocationStatus.setTextColor(Color.parseColor("#1B5E20"))
            Toast.makeText(this, "Membuka Maps untuk verifikasi...", Toast.LENGTH_SHORT).show()
            startActivity(mapIntent)
        }

        btnCheckout.setOnClickListener {
            val name = etBuyerName.text.toString().trim()
            val phone = etBuyerPhone.text.toString().trim()
            val address = etBuyerAddress.text.toString().trim()
            val selectedPaymentId = rgPayment.checkedRadioButtonId

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Mohon lengkapi data pengiriman!", Toast.LENGTH_SHORT).show()
            } else if (selectedPaymentId == -1) {
                Toast.makeText(this, "Pilih metode pembayaran!", Toast.LENGTH_SHORT).show()
            } else if (selectedLat == null) {
                Toast.makeText(this, "Mohon tandai titik lokasi peta!", Toast.LENGTH_SHORT).show()
            } else {
                val paymentMethod = if (selectedPaymentId == R.id.rbQRIS) "QRIS / Transfer" else "Tunai (COD)"

                if (paymentMethod == "QRIS / Transfer") {
                    showQRISDialog(name, phone, address, paymentMethod)
                } else {
                    processOrderToSQLite(name, phone, address, paymentMethod)
                }
            }
        }
    }

    private fun showQRISDialog(name: String, phone: String, addr: String, method: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Pembayaran Transfer")
        builder.setMessage("Silakan transfer sejumlah $totalPrice ke Rekening Petani.\n\nKlik Selesai Bayar jika sudah.")
        builder.setPositiveButton("Selesai Bayar") { _, _ ->
            processOrderToSQLite(name, phone, addr, method)
        }
        builder.setNegativeButton("Batal", null)
        builder.show()
    }

    private fun processOrderToSQLite(buyerName: String, buyerPhone: String, buyerAddress: String, method: String) {
        val orderId = "ORD-" + System.currentTimeMillis().toString()

        val statusInsert = dbHelper.addOrder(
            orderId = orderId,
            name = buyerName,
            phone = buyerPhone,
            address = buyerAddress,
            items = itemsSummary,
            total = totalPrice,
            method = method,
            lat = selectedLat!!,
            lng = selectedLng!!,
            status = "Menunggu Konfirmasi"
        )

        if (statusInsert > -1) {
            Toast.makeText(this, "Pesanan Berhasil dikirim ke Petani!", Toast.LENGTH_SHORT).show()

            // HANYA HAPUS BARANG YANG DIBELI (YANG DICENTANG TADI)
            val selectedIds = intent.getStringArrayListExtra("EXTRA_SELECTED_IDS") ?: arrayListOf()
            CartManager.items.removeAll { selectedIds.contains(it.product.id) }

            // Pindah ke halaman Status Pesanan Tunggal
            val intent = Intent(this, OrderStatusActivity::class.java)
            intent.putExtra("ORDER_ID", orderId)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Gagal menyimpan pesanan", Toast.LENGTH_SHORT).show()
        }
    }
}