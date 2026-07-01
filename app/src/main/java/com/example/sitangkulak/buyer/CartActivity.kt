package com.example.sitangkulak.buyer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.R
import com.example.sitangkulak.adapter.CartGridAdapter
import com.example.sitangkulak.database.CartManager

class CartActivity : AppCompatActivity() {

    private lateinit var rvCart: RecyclerView
    private lateinit var txtTotalPrice: TextView
    private lateinit var btnLanjut: Button
    private lateinit var adapter: CartGridAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_cart)
        supportActionBar?.title = "Keranjang Saya"

        rvCart = findViewById(R.id.rvCartGrid)
        txtTotalPrice = findViewById(R.id.txtTotalPrice)
        btnLanjut = findViewById(R.id.btnLanjutCheckout)

        rvCart.layoutManager = GridLayoutManager(this, 2)

        // Setiap kali item berubah, hitung ulang total harga dan simpan ke database permanen
        adapter = CartGridAdapter {
            calculateTotal()
            CartManager.saveCartToDatabase(this)
        }
        rvCart.adapter = adapter

        calculateTotal()

        btnLanjut.setOnClickListener {
            val selectedItems = CartManager.items.filter { adapter.selectedIds.contains(it.product.id) }

            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Pilih minimal 1 produk untuk dibeli!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var total = 0
            val sb = StringBuilder()
            val selectedIds = arrayListOf<String>()

            selectedItems.forEach {
                sb.append("• ${it.product.name} (x${it.quantity})\n")
                val priceInt = it.product.price.replace("Rp ", "").replace(".", "").trim().toInt()
                total += (priceInt * it.quantity)
                selectedIds.add(it.product.id)
            }
            val finalPriceText = "Rp ${String.format("%,d", total).replace(',', '.')} "

            val intent = Intent(this, CheckoutActivity::class.java)
            intent.putExtra("EXTRA_SUMMARY", sb.toString())
            intent.putExtra("EXTRA_TOTAL", finalPriceText)
            intent.putStringArrayListExtra("EXTRA_SELECTED_IDS", selectedIds)
            startActivity(intent)
        }
    }

    private fun calculateTotal() {
        var total = 0
        val selectedItems = CartManager.items.filter { adapter.selectedIds.contains(it.product.id) }

        selectedItems.forEach {
            val priceInt = it.product.price.replace("Rp ", "").replace(".", "").trim().toInt()
            total += (priceInt * it.quantity)
        }

        val finalPriceText = "Rp ${String.format("%,d", total).replace(',', '.')}"
        txtTotalPrice.text = finalPriceText
        btnLanjut.isEnabled = selectedItems.isNotEmpty()

        if (CartManager.items.isEmpty()) {
            txtTotalPrice.text = "Keranjang Kosong"
        }
    }
}