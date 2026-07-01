package com.example.sitangkulak.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.sitangkulak.buyer.MainActivity
import com.example.sitangkulak.R

class DashboardAdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)
        supportActionBar?.hide()

        val cardSupply: CardView = findViewById(R.id.cardSupply)
        val cardOrders: CardView = findViewById(R.id.cardOrders)
        val cardManage: CardView = findViewById(R.id.cardManage)
        val cardReport: CardView = findViewById(R.id.cardReport)
        val cardArchive: CardView = findViewById(R.id.cardArchive)
        val cardProfile: CardView = findViewById(R.id.cardProfile)
        val btnLogout: Button = findViewById(R.id.btnLogout)

        // 1. Menu Pasok Sayur
        cardSupply.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        // 2. Menu Pesanan Baru (List incoming)
        cardOrders.setOnClickListener {
            startActivity(Intent(this, OrderListActivity::class.java))
        }

        // 3. Menu Kelola Produk
        cardManage.setOnClickListener {
            startActivity(Intent(this, ManageProductsActivity::class.java))
        }

        // 4. Menu Laporan Omzet (Baru Aktif)
        cardReport.setOnClickListener {
            startActivity(Intent(this, ReportOmzetActivity::class.java))
        }

        // 5. Menu Arsip Selesai (Baru Aktif)
        cardArchive.setOnClickListener {
            startActivity(Intent(this, OrderArchiveActivity::class.java))
        }

        // 6. Menu Profil & Rekening
        cardProfile.setOnClickListener {
            startActivity(Intent(this, ProfileAdminActivity::class.java))
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}