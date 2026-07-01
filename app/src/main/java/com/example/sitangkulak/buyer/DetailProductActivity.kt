package com.example.sitangkulak.buyer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.bumptech.glide.Glide
import com.example.sitangkulak.R
import com.example.sitangkulak.database.CartManager
import com.example.sitangkulak.model.CartItem
import com.example.sitangkulak.model.Product

class DetailProductActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_detail_product)
        supportActionBar?.hide()

        // 1. Tangkap Seluruh Data Intent dari Beranda
        val productId = intent.getStringExtra("EXTRA_ID") ?: ""
        val productName = intent.getStringExtra("EXTRA_NAME") ?: ""
        val productPrice = intent.getStringExtra("EXTRA_PRICE") ?: ""
        val productStock = intent.getStringExtra("EXTRA_STOCK") ?: ""
        val farmerName = intent.getStringExtra("EXTRA_FARMER") ?: "Petani Lokal"
        val farmerLocation = intent.getStringExtra("EXTRA_LOCATION") ?: "Sukabumi"
        val productImageUrl = intent.getStringExtra("EXTRA_IMAGE_URL") ?: ""

        // Tangkap data deskripsi dinamis dari DB lewat Adapter
        val productDesc = intent.getStringExtra("EXTRA_DESC") ?: "Sayuran segar langsung dari kebun."

        // 2. Inisialisasi View UI
        val imgDetailProduct = findViewById<ImageView>(R.id.imgDetailProduct)
        val btnBack = findViewById<CardView>(R.id.btnBack)

        val txtName = findViewById<TextView>(R.id.txtDetailName)
        val txtPrice = findViewById<TextView>(R.id.txtDetailPrice)
        val txtStock = findViewById<TextView>(R.id.txtDetailStock)
        val txtFarmer = findViewById<TextView>(R.id.txtDetailFarmer)
        val txtLocation = findViewById<TextView>(R.id.txtDetailLocation)
        val txtDesc = findViewById<TextView>(R.id.txtDetailDesc) // Inisialisasi TextView deskripsi

        val btnAddToCart = findViewById<LinearLayout>(R.id.btnAddToCart)
        val btnBuyNow = findViewById<Button>(R.id.btnBuyNow)

        // 3. Set Data Asli ke Layar Tampilan Pembeli
        txtName.text = productName
        txtPrice.text = productPrice
        txtStock.text = "Sisa Stok: $productStock kg"
        txtFarmer.text = farmerName
        txtLocation.text = "📍 $farmerLocation"
        txtDesc.text = productDesc // Tampilkan deskripsi asli ketikan petani!

        // Load Foto Produk
        if (productImageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(productImageUrl)
                .placeholder(R.drawable.logo_tangkulak)
                .into(imgDetailProduct)
        } else {
            imgDetailProduct.setImageResource(R.drawable.logo_tangkulak)
        }

        btnBack.setOnClickListener {
            finish()
        }

        // Bikin Object Product lengkap untuk keranjang
        val currentProduct = Product(
            id = productId,
            name = productName,
            price = productPrice,
            stock = productStock,
            farmerName = farmerName,
            location = farmerLocation,
            description = productDesc, // Sertakan deskripsi di model keranjang
            coordinates = "",
            imageUrl = productImageUrl
        )

        btnAddToCart.setOnClickListener {
            addToCartLogic(currentProduct)
            Toast.makeText(this, "$productName dimasukkan ke keranjang", Toast.LENGTH_SHORT).show()
        }

        btnBuyNow.setOnClickListener {
            addToCartLogic(currentProduct)
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun addToCartLogic(product: Product) {
        val existingItem = CartManager.items.find { it.product.id == product.id }
        if (existingItem != null) {
            existingItem.quantity += 1
        } else {
            CartManager.items.add(CartItem(product, 1))
        }
    }
}