package com.example.ika_biskuat

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditProfileActivity : AppCompatActivity() {

    private val prefsName = "user_pref"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val etNama = findViewById<EditText>(R.id.etNama)
        val etKebun = findViewById<EditText>(R.id.etKebun)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)

        etNama.setText(prefs.getString("profile_name", "Riska Anjani"))
        etKebun.setText(prefs.getString("profile_kebun", "Kebun Rumbai"))

        btnBack.setOnClickListener { finish() }

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val kebun = etKebun.text.toString().trim().ifEmpty { "Kebun Rumbai" }

            if (nama.isEmpty()) {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit()
                .putString("profile_name", nama)
                .putString("profile_kebun", kebun)
                .apply()

            Toast.makeText(this, "Profil disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}