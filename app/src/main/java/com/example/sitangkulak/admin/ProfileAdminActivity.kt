package com.example.sitangkulak.admin

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sitangkulak.R
import com.google.android.material.textfield.TextInputEditText

class ProfileAdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_profile)

        supportActionBar?.title = "Profil & Rekening"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val etBank = findViewById<TextInputEditText>(R.id.etBankName)
        val etRekening = findViewById<TextInputEditText>(R.id.etAccountNumber)
        val btnSave = findViewById<Button>(R.id.btnSaveProfile)

        // Mengakses penyimpanan memori lokal HP (SharedPreferences)
        val sharedPref = getSharedPreferences("AdminProfile", MODE_PRIVATE)

        // Menampilkan data lama jika sudah pernah diisi
        etBank.setText(sharedPref.getString("BANK_NAME", ""))
        etRekening.setText(sharedPref.getString("ACCOUNT_NUMBER", ""))

        // Menyimpan data baru saat tombol diklik
        btnSave.setOnClickListener {
            val bank = etBank.text.toString().trim()
            val rekening = etRekening.text.toString().trim()

            if (bank.isNotEmpty() && rekening.isNotEmpty()) {
                val editor = sharedPref.edit()
                editor.putString("BANK_NAME", bank)
                editor.putString("ACCOUNT_NUMBER", rekening)
                editor.apply() // Eksekusi simpan permanen

                Toast.makeText(this, "Data Rekening Tersimpan!", Toast.LENGTH_SHORT).show()
                finish() // Kembali ke dasbor
            } else {
                Toast.makeText(this, "Harap isi kedua kolom!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Mengaktifkan tombol panah back di pojok kiri atas
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}