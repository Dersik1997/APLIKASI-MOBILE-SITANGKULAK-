package com.example.sitangkulak

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class CartActivity : AppCompatActivity() {

    // Variabel untuk menyimpan koordinat lokasi
    private var selectedLat: Double? = null
    private var selectedLng: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)
        supportActionBar?.hide()

        // 1. Inisialisasi View Input
        val etBuyerName = findViewById<EditText>(R.id.etBuyerName)
        val etBuyerPhone = findViewById<EditText>(R.id.etBuyerPhone)
        val etBuyerAddress = findViewById<EditText>(R.id.etBuyerAddress)
        val btnSelectLocation = findViewById<androidx.cardview.widget.CardView>(R.id.btnSelectLocation)
        val txtLocationStatus = findViewById<TextView>(R.id.txtLocationStatus)

        val txtSummary = findViewById<TextView>(R.id.txtCartSummary)
        val txtTotalPrice = findViewById<TextView>(R.id.txtTotalPrice)
        val rgPayment = findViewById<RadioGroup>(R.id.rgPayment)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)

        // 2. Hitung Total dan Rincian Pesanan
        var total = 0
        val sb = StringBuilder()
        CartManager.items.forEach {
            sb.append("${it.product.name} (x${it.quantity})\n")
            // Menghapus format Rp dan titik agar bisa dihitung
            val priceInt = it.product.price.replace("Rp ", "").replace(".", "").trim().toInt()
            total += (priceInt * it.quantity)
        }

        val finalPriceText = "Rp ${String.format("%, d", total).replace(',', '.')}"
        txtSummary.text = if (sb.isEmpty()) "Keranjang Kosong" else sb.toString()
        txtTotalPrice.text = finalPriceText

        // 3. Logika Membuka Peta
        btnSelectLocation.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:0,0?q=Sukabumi")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            // Simulasi koordinat (Bisa dikembangkan dengan FusedLocationProvider)
            selectedLat = -6.9211
            selectedLng = 106.9266

            txtLocationStatus.text = "Lokasi Pengiriman Ditandai ✓"
            txtLocationStatus.setTextColor(Color.parseColor("#1B5E20"))
            Toast.makeText(this, "Membuka Maps untuk verifikasi alamat...", Toast.LENGTH_SHORT).show()
            startActivity(mapIntent)
        }

        // 4. Logika Tombol Checkout
        btnCheckout.setOnClickListener {
            val name = etBuyerName.text.toString().trim()
            val phone = etBuyerPhone.text.toString().trim()
            val address = etBuyerAddress.text.toString().trim()
            val selectedPaymentId = rgPayment.checkedRadioButtonId

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Mohon lengkapi data pengiriman!", Toast.LENGTH_SHORT).show()
            } else if (CartManager.items.isEmpty()) {
                Toast.makeText(this, "Keranjang Anda masih kosong!", Toast.LENGTH_SHORT).show()
            } else if (selectedPaymentId == -1) {
                Toast.makeText(this, "Pilih metode pembayaran!", Toast.LENGTH_SHORT).show()
            } else if (selectedLat == null) {
                Toast.makeText(this, "Mohon tandai titik lokasi peta!", Toast.LENGTH_SHORT).show()
            } else {
                val paymentMethod = if (selectedPaymentId == R.id.rbQRIS) "QRIS" else "Tunai (COD)"

                if (paymentMethod == "QRIS") {
                    showQRISDialog(name, phone, address, sb.toString(), finalPriceText)
                } else {
                    processOrderToFirebase(name, phone, address, sb.toString(), finalPriceText, "Tunai (COD)")
                }
            }
        }
    }

    private fun showQRISDialog(name: String, phone: String, addr: String, items: String, price: String) {
        val builder = AlertDialog.Builder(this, R.style.CustomDialog)
        val view = layoutInflater.inflate(R.layout.dialog_qris, null)
        builder.setView(view)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        view.findViewById<Button>(R.id.btnSelesaiBayar).setOnClickListener {
            dialog.dismiss()
            processOrderToFirebase(name, phone, addr, items, price, "QRIS")
        }

        view.findViewById<TextView>(R.id.btnBatal).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun processOrderToFirebase(
        buyerName: String,
        buyerPhone: String,
        buyerAddress: String,
        itemsSummary: String,
        totalPrice: String,
        method: String
    ) {
        val dbRef = FirebaseDatabase.getInstance().getReference("orders")
        val orderId = dbRef.push().key ?: return

        // Data yang akan dikirim ke Firebase
        val orderData = HashMap<String, Any>()
        orderData["orderId"] = orderId
        orderData["buyerName"] = buyerName
        orderData["buyerPhone"] = buyerPhone
        orderData["buyerAddress"] = buyerAddress
        orderData["itemsSummary"] = itemsSummary
        orderData["totalPrice"] = totalPrice
        orderData["paymentMethod"] = method
        orderData["latitude"] = selectedLat!!
        orderData["longitude"] = selectedLng!!
        orderData["status"] = "Menunggu Konfirmasi"

        // Contoh Data Petani (Bisa diambil dari data produk)
        orderData["farmerName"] = "Muhammad Ridwan"
        orderData["farmerPhone"] = "081234567890"

        dbRef.child(orderId).setValue(orderData).addOnSuccessListener {
            Toast.makeText(this, "Pesanan Berhasil dikirim!", Toast.LENGTH_SHORT).show()

            // Pindah ke Halaman Status untuk Tracking
            val intent = Intent(this, OrderStatusActivity::class.java)
            intent.putExtra("ORDER_ID", orderId)
            startActivity(intent)

            CartManager.clearCart()
            finish()
        }.addOnFailureListener {
            Toast.makeText(this, "Gagal mengirim pesanan: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }
}