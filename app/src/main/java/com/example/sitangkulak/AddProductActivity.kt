package com.example.sitangkulak

import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class AddProductActivity : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var txtLabel: TextView
    private lateinit var txtLocationStatus: TextView
    private lateinit var etName: TextInputEditText
    private lateinit var etPrice: TextInputEditText
    private lateinit var etStock: TextInputEditText // Tambahan kolom stok
    private lateinit var etAddress: TextInputEditText

    // Inisialisasi Firebase Reference
    private lateinit var database: DatabaseReference

    private var imageUri: Uri? = null
    private var gardenCoordinates: String = ""

    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            imageUri = it
            imgPreview.setImageURI(it)
            imgPreview.setPadding(0, 0, 0, 0)
            txtLabel.text = "Foto Berhasil Dipilih"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)
        supportActionBar?.hide()

        // Hubungkan ke URL Firebase Realtime Database
        database = FirebaseDatabase.getInstance("https://si-tangkulak-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("products")

        // Inisialisasi View berdasarkan ID di XML
        imgPreview = findViewById(R.id.imgPreview)
        txtLabel = findViewById(R.id.txtLabelImage)
        txtLocationStatus = findViewById(R.id.txtLocationStatus)
        etName = findViewById(R.id.etProductName)
        etPrice = findViewById(R.id.etProductPrice)
        etStock = findViewById(R.id.etProductStock) // Hubungkan ID stok
        etAddress = findViewById(R.id.etGardenAddress)

        // Logika Pilih Gambar
        findViewById<CardView>(R.id.cardSelectImage).setOnClickListener { getImage.launch("image/*") }

        // Logika Pilih Lokasi
        findViewById<CardView>(R.id.btnSelectLocation).setOnClickListener {
            // Simulasi koordinat GPS
            gardenCoordinates = "-6.9211, 106.9267"
            txtLocationStatus.text = "Lokasi Ditandai: $gardenCoordinates"
            Toast.makeText(this, "Titik GPS Kebun Tersimpan", Toast.LENGTH_SHORT).show()
        }

        // Logika Simpan Produk
        findViewById<MaterialButton>(R.id.btnSaveProduct).setOnClickListener {
            val nama = etName.text.toString().trim()
            val harga = etPrice.text.toString().trim()
            val stok = etStock.text.toString().trim() // Ambil nilai stok
            val alamat = etAddress.text.toString().trim()

            // Validasi kelengkapan data
            if (nama.isNotEmpty() && harga.isNotEmpty() && stok.isNotEmpty() && alamat.isNotEmpty()) {
                val productId = database.push().key ?: ""

                // Mapping data ke model Product
                val product = Product(
                    id = productId,
                    name = nama,
                    price = "Rp $harga",
                    stock = stok, // Simpan data stok
                    farmerName = "Muhammad Ridwan",
                    location = alamat,
                    coordinates = gardenCoordinates,
                    imageUrl = (imageUri?.toString() ?: "")
                )

                // Simpan ke Firebase
                database.child(productId).setValue(product).addOnSuccessListener {
                    Toast.makeText(this, "Produk $nama berhasil dipasok!", Toast.LENGTH_LONG).show()
                    finish()
                }.addOnFailureListener {
                    Toast.makeText(this, "Gagal simpan: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Mohon lengkapi semua data termasuk stok!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}