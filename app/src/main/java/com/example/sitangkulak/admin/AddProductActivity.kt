package com.example.sitangkulak.admin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.sitangkulak.R
import com.example.sitangkulak.database.DatabaseHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class AddProductActivity : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var txtLabel: TextView
    private lateinit var txtLocationStatus: TextView
    private lateinit var etName: TextInputEditText
    private lateinit var etFarmer: TextInputEditText // Tambah ini
    private lateinit var etPrice: TextInputEditText
    private lateinit var etStock: TextInputEditText
    private lateinit var etAddress: TextInputEditText
    private lateinit var etDesc: TextInputEditText // Tambah ini
    private lateinit var btnSaveProduct: MaterialButton

    private lateinit var dbHelper: DatabaseHelper
    private var imageUri: Uri? = null
    private var gardenCoordinates: String = "-6.9211,106.9267"

    private var isEditMode = false
    private var productId: String? = null

    private val getImage = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            imageUri = it
            contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)

            imgPreview.imageTintList = null
            imgPreview.clearColorFilter()
            imgPreview.setImageURI(it)
            imgPreview.setPadding(0, 0, 0, 0)
            imgPreview.scaleType = ImageView.ScaleType.CENTER_CROP

            txtLabel.text = "Foto Berhasil Dipilih"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_add_product)
        supportActionBar?.hide()

        dbHelper = DatabaseHelper(this)

        imgPreview = findViewById(R.id.imgPreview)
        txtLabel = findViewById(R.id.txtLabelImage)
        txtLocationStatus = findViewById(R.id.txtLocationStatus)
        etName = findViewById(R.id.etProductName)
        etFarmer = findViewById(R.id.etFarmerName) // Hubungkan XML
        etPrice = findViewById(R.id.etProductPrice)
        etStock = findViewById(R.id.etProductStock)
        etAddress = findViewById(R.id.etGardenAddress)
        etDesc = findViewById(R.id.etProductDesc) // Hubungkan XML
        btnSaveProduct = findViewById(R.id.btnSaveProduct)

        // Tombol Kembali
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Cek Mode Edit
        if (intent.hasExtra("EXTRA_ID")) {
            isEditMode = true
            productId = intent.getStringExtra("EXTRA_ID")

            etName.setText(intent.getStringExtra("EXTRA_NAME"))
            etFarmer.setText(intent.getStringExtra("EXTRA_FARMER"))
            val cleanPrice = intent.getStringExtra("EXTRA_PRICE")?.replace("Rp ", "")?.replace(".", "")?.trim()
            etPrice.setText(cleanPrice)
            etStock.setText(intent.getStringExtra("EXTRA_STOCK"))
            etAddress.setText(intent.getStringExtra("EXTRA_LOCATION"))
            etDesc.setText(intent.getStringExtra("EXTRA_DESC"))

            val savedImageUrl = intent.getStringExtra("EXTRA_IMAGE_URL")
            if (!savedImageUrl.isNullOrEmpty()) {
                imageUri = Uri.parse(savedImageUrl)
                imgPreview.imageTintList = null
                imgPreview.clearColorFilter()
                imgPreview.setImageURI(imageUri)
                imgPreview.setPadding(0, 0, 0, 0)
                imgPreview.scaleType = ImageView.ScaleType.CENTER_CROP
                txtLabel.text = "Foto Produk Saat Ini"
            }
            btnSaveProduct.text = "Perbarui Data Produk"
        }

        findViewById<CardView>(R.id.cardSelectImage).setOnClickListener {
            getImage.launch(arrayOf("image/*"))
        }

        findViewById<CardView>(R.id.btnSelectLocation).setOnClickListener {
            txtLocationStatus.text = "Lokasi Ditandai (Sukabumi)"
            Toast.makeText(this, "Koordinat GPS disimpan!", Toast.LENGTH_SHORT).show()
        }

        btnSaveProduct.setOnClickListener {
            val nama = etName.text.toString().trim()
            val petani = etFarmer.text.toString().trim()
            val harga = etPrice.text.toString().trim()
            val stok = etStock.text.toString().trim()
            val alamat = etAddress.text.toString().trim()
            val deskripsi = etDesc.text.toString().trim()

            if (nama.isNotEmpty() && petani.isNotEmpty() && harga.isNotEmpty() && stok.isNotEmpty() && alamat.isNotEmpty() && deskripsi.isNotEmpty()) {
                if (isEditMode) {
                    val rowsAffected = dbHelper.updateProduct(
                        id = productId!!,
                        name = nama,
                        price = "Rp $harga",
                        stock = stok,
                        farmerName = petani,
                        location = alamat,
                        description = deskripsi,
                        imageUrl = (imageUri?.toString() ?: "")
                    )
                    if (rowsAffected > 0) {
                        Toast.makeText(this, "Produk diperbarui!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal memperbarui data", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val uniqueId = System.currentTimeMillis().toString()

                    val statusInsert = dbHelper.addProduct(
                        id = uniqueId,
                        name = nama,
                        price = "Rp $harga",
                        stock = stok,
                        farmerName = petani, // Dinamis sesuai isi form ketikan petani
                        location = alamat,
                        description = deskripsi, // Masuk ke DB lokal
                        coordinates = gardenCoordinates,
                        imageUrl = (imageUri?.toString() ?: "")
                    )
                    if (statusInsert > -1) {
                        Toast.makeText(this, "Produk $nama berhasil dipasok!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal menyimpan ke database lokal", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Lengkapi seluruh form!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}