package com.example.ika_biskuat

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class InputPanenActivity : AppCompatActivity() {

    private val rupiahFormat: NumberFormat by lazy {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_panen)

        val btnBack = findViewById<ImageView>(R.id.btnBackPanen)
        val etBlokLahan = findViewById<EditText>(R.id.etBlokLahan)
        val etBeratTbs = findViewById<EditText>(R.id.etBeratTbs)
        val etHargaTbs = findViewById<EditText>(R.id.etHargaTbs)

        val tvTotalKotor = findViewById<TextView>(R.id.tvTotalKotor)
        val tvPotPupuk = findViewById<TextView>(R.id.tvPotPupuk)
        val tvPotRacun = findViewById<TextView>(R.id.tvPotRacun)
        val tvUangBersih = findViewById<TextView>(R.id.tvUangBersih)
        val btnSimpanPanen = findViewById<MaterialButton>(R.id.btnSimpanPanen)

        btnBack.setOnClickListener { finish() }

        fun hitungAutoSplit() {
            val berat = etBeratTbs.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val harga = etHargaTbs.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val total = berat * harga

            val potPupuk = total * 0.30
            val potRacun = total * 0.10
            val bersih = total * 0.60

            tvTotalKotor.text = rupiahFormat.format(total)
            tvPotPupuk.text = "- ${rupiahFormat.format(potPupuk)}"
            tvPotRacun.text = "- ${rupiahFormat.format(potRacun)}"
            tvUangBersih.text = rupiahFormat.format(bersih)
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hitungAutoSplit()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        }

        etBeratTbs.addTextChangedListener(textWatcher)
        etHargaTbs.addTextChangedListener(textWatcher)
        hitungAutoSplit()

        btnSimpanPanen.setOnClickListener {
            val blok = etBlokLahan.text.toString().trim()
            val berat = etBeratTbs.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val harga = etHargaTbs.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0

            if (blok.isEmpty()) {
                etBlokLahan.error = "Nama blok lahan wajib diisi"
                etBlokLahan.requestFocus()
                return@setOnClickListener
            }
            if (berat <= 0.0) {
                etBeratTbs.error = "Berat TBS harus lebih dari 0"
                etBeratTbs.requestFocus()
                return@setOnClickListener
            }
            if (harga <= 0.0) {
                etHargaTbs.error = "Harga TBS harus lebih dari 0"
                etHargaTbs.requestFocus()
                return@setOnClickListener
            }

            // TODO: Hubungkan penyimpanan data panen (Supabase / lokal) di sini
            Toast.makeText(
                this,
                "Data panen $blok (${rupiahFormat.format(berat * harga)}) siap disimpan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }
}