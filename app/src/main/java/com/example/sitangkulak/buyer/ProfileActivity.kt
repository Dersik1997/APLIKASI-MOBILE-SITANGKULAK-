package com.example.sitangkulak.buyer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.sitangkulak.LoginActivity
import com.example.sitangkulak.R

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_profile)

        // Memunculkan tombol back di ActionBar atas
        supportActionBar?.title = "Akun Saya"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val btnAdminLogin = findViewById<Button>(R.id.btnAdminLogin)

        // Akses langsung ke halaman Login Admin
        btnAdminLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }

    // Fungsi untuk tombol back (kembali ke MainActivity)
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}