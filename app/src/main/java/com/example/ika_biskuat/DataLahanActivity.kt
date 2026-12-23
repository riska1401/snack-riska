package com.example.ika_biskuat

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class DataLahanActivity : AppCompatActivity() {

    private val daftarLahan = mutableListOf(
        "Blok A Utama — 2,5 Ha (Usia 8 Tahun)",
        "Blok B Timur — 1,8 Ha (Usia 6 Tahun)",
        "Blok C Selatan — 3,0 Ha (Usia 10 Tahun)",
        "Blok D Rumbai — 1,2 Ha (Usia 4 Tahun)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_lahan)

        val btnBack = findViewById<ImageView>(R.id.btnBackLahan)
        val lvDataLahan = findViewById<ListView>(R.id.lvDataLahan)
        val btnTambahLahan = findViewById<MaterialButton>(R.id.btnTambahLahan)

        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_1,
            daftarLahan
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val textView = view.findViewById<TextView>(android.R.id.text1)
                textView.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textView.setBackgroundColor(ContextCompat.getColor(context, R.color.white))
                textView.setPadding(36, 28, 36, 28)
                textView.textSize = 14f
                return view
            }
        }
        lvDataLahan.adapter = adapter

        btnBack.setOnClickListener { finish() }

        lvDataLahan.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(this, "Memilih: ${daftarLahan[position]}", Toast.LENGTH_SHORT).show()
        }

        btnTambahLahan.setOnClickListener {
            val input = EditText(this).apply {
                hint = "Contoh: Blok E Barat — 2,0 Ha"
                setPadding(48, 32, 48, 32)
            }
            AlertDialog.Builder(this)
                .setTitle("Tambah Blok Lahan")
                .setView(input)
                .setPositiveButton("Tambah") { _, _ ->
                    val namaBaru = input.text.toString().trim()
                    if (namaBaru.isNotEmpty()) {
                        daftarLahan.add(namaBaru)
                        adapter.notifyDataSetChanged()
                        Toast.makeText(this, "Blok lahan ditambahkan", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}