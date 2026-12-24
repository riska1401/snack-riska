package com.example.ika_biskuat

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.util.Locale

class DataLahanActivity : AppCompatActivity() {

    private data class BlokLahan(
        val nama: String,
        val luasHa: Double,
        val usiaTahun: Int
    )

    private val daftarLahan = mutableListOf(
        BlokLahan("Blok A Utama", 2.5, 8),
        BlokLahan("Blok B Timur", 1.8, 6),
        BlokLahan("Blok C Selatan", 3.0, 10),
        BlokLahan("Blok D Rumbai", 1.2, 4)
    )

    private lateinit var tvRingkasanLahan: TextView
    private lateinit var adapter: LahanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_lahan)

        val btnBack = findViewById<ImageView>(R.id.btnBackLahan)
        val rvDaftarLahan = findViewById<RecyclerView>(R.id.rvDaftarLahan)
        val btnTambahLahan = findViewById<MaterialButton>(R.id.btnTambahLahan)
        tvRingkasanLahan = findViewById(R.id.tvRingkasanLahan)

        adapter = LahanAdapter(
            items = daftarLahan,
            onClick = { blok ->
                Toast.makeText(
                    this,
                    "${blok.nama} • ${formatHa(blok.luasHa)} Ha • Usia ${blok.usiaTahun} Tahun",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onLongClick = { position, blok ->
                AlertDialog.Builder(this)
                    .setTitle(blok.nama)
                    .setItems(arrayOf("Hapus Blok")) { _, which ->
                        if (which == 0) {
                            daftarLahan.removeAt(position)
                            adapter.notifyItemRemoved(position)
                            updateRingkasan()
                            Toast.makeText(this, "Blok dihapus", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .show()
            }
        )

        rvDaftarLahan.layoutManager = LinearLayoutManager(this)
        rvDaftarLahan.adapter = adapter
        updateRingkasan()

        btnBack.setOnClickListener { finish() }

        btnTambahLahan.setOnClickListener {
            showTambahBlokDialog()
        }
    }

    private fun showTambahBlokDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }

        val etNama = EditText(this).apply {
            hint = "Nama Blok (mis. Blok E Barat)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        val etLuas = EditText(this).apply {
            hint = "Luas (Ha, mis. 2.0)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etUsia = EditText(this).apply {
            hint = "Usia tanaman (tahun, mis. 5)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        container.addView(etNama)
        container.addView(etLuas)
        container.addView(etUsia)

        AlertDialog.Builder(this)
            .setTitle("Tambah Blok Lahan")
            .setView(container)
            .setPositiveButton("Tambah") { _, _ ->
                val nama = etNama.text.toString().trim()
                val luas = etLuas.text.toString().replace(",", ".").toDoubleOrNull() ?: 1.0
                val usia = etUsia.text.toString().toIntOrNull() ?: 5

                if (nama.isNotEmpty()) {
                    daftarLahan.add(BlokLahan(nama, luas, usia))
                    adapter.notifyItemInserted(daftarLahan.lastIndex)
                    updateRingkasan()
                    Toast.makeText(this, "Blok lahan ditambahkan", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Nama blok wajib diisi", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateRingkasan() {
        val totalHa = daftarLahan.sumOf { it.luasHa }
        tvRingkasanLahan.text = "${daftarLahan.size} Blok • Total ${formatHa(totalHa)} Ha"
    }

    private fun formatHa(value: Double): String {
        return String.format(Locale("id", "ID"), "%.1f", value)
    }

    private class LahanAdapter(
        private val items: List<BlokLahan>,
        private val onClick: (BlokLahan) -> Unit,
        private val onLongClick: (Int, BlokLahan) -> Unit
    ) : RecyclerView.Adapter<LahanAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvInisial: TextView = view.findViewById(R.id.tvInisialBlok)
            val tvNama: TextView = view.findViewById(R.id.tvNamaBlok)
            val tvUsia: TextView = view.findViewById(R.id.tvUsiaBlok)
            val tvDetail: TextView = view.findViewById(R.id.tvDetailBlok)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_blok_lahan, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            val luasStr = String.format(Locale("id", "ID"), "%.1f", item.luasHa)
            val huruf = item.nama
                .removePrefix("Blok ")
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "B"

            holder.tvInisial.text = huruf
            holder.tvNama.text = item.nama
            holder.tvUsia.text = "${item.usiaTahun} Thn"
            holder.tvDetail.text = "$luasStr Ha • Usia ${item.usiaTahun} Tahun"

            holder.itemView.setOnClickListener { onClick(item) }
            holder.itemView.setOnLongClickListener {
                onLongClick(position, item)
                true
            }
        }

        override fun getItemCount(): Int = items.size
    }
}