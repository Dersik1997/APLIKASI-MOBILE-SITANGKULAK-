package com.example.sitangkulak

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.sitangkulak.buyer.MainActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth_splash)

        // Sembunyikan ActionBar agar layar bersih
        supportActionBar?.hide()

        val logoTangkulak: ImageView = findViewById(R.id.logoTangkulak)
        val textTangkulak: TextView = findViewById(R.id.textTangkulak)

        // TAHAP 1: Sembunyikan logo & teks saat aplikasi pertama kali terbuka
        logoTangkulak.visibility = View.INVISIBLE
        textTangkulak.visibility = View.INVISIBLE

        // TAHAP 2: Setelah layar putih 1.5 detik, munculkan animasi
        Handler(Looper.getMainLooper()).postDelayed({

            // Setel agar terlihat
            logoTangkulak.visibility = View.VISIBLE
            textTangkulak.visibility = View.VISIBLE

            // Pastikan alpha kembali ke 1 (tidak transparan)
            logoTangkulak.alpha = 1f
            textTangkulak.alpha = 1f

            // Jalankan animasi fade_in
            val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            logoTangkulak.startAnimation(fadeIn)
            textTangkulak.startAnimation(fadeIn)

        }, 1500)

        // TAHAP 3: Berpindah ke MainActivity setelah total 5 detik
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)

            // Transisi halus saat pindah halaman
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            finish()
        }, 5000)
    }
}