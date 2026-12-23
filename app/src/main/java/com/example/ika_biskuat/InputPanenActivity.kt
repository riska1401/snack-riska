package com.example.ika_biskuat

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class InputPanenActivity : AppCompatActivity() {

    private val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_panen)

        val btnBack = findViewById<ImageView>(R.id.btnBackPanen)
        val etBlokLahan = findViewById<EditText>(R.id.etBlokLahan)
        val etBeratTbs = findViewById<EditText>(R.id.etBeratTbs)
        val etHargaTbs = findViewById<EditText>(R.id.etHargaTbs)
        val tvSplitPupuk = findViewById<TextView>(R.id.tvSplitPupuk)
        val tvSplitRacun = findViewById<TextView>(R.id.tvSplitRacun)
        val tvSplitBersih = findViewById<TextView>(R.id.tvSplitBersih)
        val btnSimpanPanen = findViewById<MaterialButton>(R.id.btnSimpanPanen)

        btnBack.setOnClickListener { finish() }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val berat = etBeratTbs.text.toString().toDoubleOrNull() ?: 0.0
                val harga = etHargaTbs.text.toString().toDoubleOrNull() ?: 0.0
                val total = berat * harga

                tvSplitPupuk.text = "• Tabungan Pupuk (30%): ${rupiahFormat.format(total * 0.30)}"
                tvSplitRacun.text = "• Tabungan Racun (10%): ${rupiahFormat.format(total * 0.10)}"
                tvSplitBersih.text = "• Pendapatan Bersih (60%): ${rupiahFormat.format(total * 0.60)}"
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etBeratTbs.addTextChangedListener(textWatcher)
        etHargaTbs.addTextChangedListener(textWatcher)

        btnSimpanPanen.setOnClickListener {
            val blok = etBlokLahan.text.toString().trim()
            val berat = etBeratTbs.text.toString().toDoubleOrNull() ?: 0.0
            val harga = etHargaTbs.text.toString().toDoubleOrNull() ?: 0.0

            if (blok.isEmpty() || berat <= 0 || harga <= 0) {
                Toast.makeText(this, "Lengkapi semua data panen terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val total = berat * harga
            AlertDialog.Builder(this)
                .setTitle("Konfirmasi Simpan Panen")
                .setMessage(
                    "Blok: $blok\n" +
                            "Total Pendapatan: ${rupiahFormat.format(total)}\n\n" +
                            "Simpan data hasil panen ini?"
                )
                .setPositiveButton("Simpan") { _, _ ->
                    Toast.makeText(this, "Data panen $blok berhasil disimpan!", Toast.LENGTH_LONG).show()
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}