package com.example.ika_biskuat

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SecurityActivity : AppCompatActivity() {

    private val prefsName = "user_pref"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_security)

        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvEmail = findViewById<TextView>(R.id.tvAkunAktif)
        val etSandi = findViewById<EditText>(R.id.etSandiBaru)
        val btnUpdate = findViewById<Button>(R.id.btnUpdateSandi)

        val email = prefs.getString("user_email", "riska24ti@mahasiswa.pcr.ac.id")
            ?: "riska24ti@mahasiswa.pcr.ac.id"
        tvEmail.text = "Akun aktif: $email"

        btnBack.setOnClickListener { finish() }

        btnUpdate.setOnClickListener {
            val sandiBaru = etSandi.text.toString().trim()
            if (sandiBaru.length < 6) {
                Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putString("user_password", sandiBaru).apply()
            Toast.makeText(this, "Kata sandi berhasil diperbarui", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}