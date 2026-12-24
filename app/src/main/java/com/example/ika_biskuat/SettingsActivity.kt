package com.example.ika_biskuat

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {

    private val prefsName = "user_pref"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val swNotif = findViewById<SwitchMaterial>(R.id.swNotif)
        val swAutoSplit = findViewById<SwitchMaterial>(R.id.swAutoSplit)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanPengaturan)

        swNotif.isChecked = prefs.getBoolean("notif_enabled", true)
        swAutoSplit.isChecked = prefs.getBoolean("auto_split_enabled", true)

        btnBack.setOnClickListener { finish() }

        btnSimpan.setOnClickListener {
            prefs.edit()
                .putBoolean("notif_enabled", swNotif.isChecked)
                .putBoolean("auto_split_enabled", swAutoSplit.isChecked)
                .apply()
            Toast.makeText(this, "Pengaturan disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}