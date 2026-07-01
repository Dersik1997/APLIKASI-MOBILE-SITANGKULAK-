package com.example.sitangkulak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sitangkulak.admin.DashboardAdminActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth_login)

        supportActionBar?.hide()

        val btnLogin: Button = findViewById(R.id.btnLogin)
        val etEmail: EditText = findViewById(R.id.etEmail)
        val etPassword: EditText = findViewById(R.id.etPassword)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString()
            val pass = etPassword.text.toString()

            // Logika login untuk Petani (Pengelola)
            if (email == "admin@tangkulak.com" && pass == "admin123") {
                Toast.makeText(this, "Selamat Datang, Pak Tani!", Toast.LENGTH_SHORT).show()

                // Berpindah ke Dashboard khusus Petani
                val intent = Intent(this, DashboardAdminActivity::class.java)
                startActivity(intent)

                // Menutup LoginActivity agar tidak bisa kembali ke sini dengan tombol Back
                finish()
            } else {
                Toast.makeText(this, "Email atau Password Salah", Toast.LENGTH_SHORT).show()
            }
        }
    }
}