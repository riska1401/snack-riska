package com.example.ika_biskuat

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class NotificationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        val btnBack = findViewById<ImageView>(R.id.btnBackNotif)
        val lvNotifikasi = findViewById<ListView>(R.id.lvNotifikasi)

        val listNotif = listOf(
            "Panen Blok A Utama berhasil dicatat (2.500 Kg)\nAuto-split saldo pupuk & racun telah diperbarui.\n🕒 Hari ini, 14:20 WIB",
            "Pengajuan penukaran 2 sak Pupuk NPK disetujui KUD Mitra.\n🕒 Hari ini, 09:15 WIB",
            "Pengingat jadwal pemupukan semester II untuk Blok B Timur.\n🕒 Kemarin, 08:00 WIB",
            "Laporan keuangan bulan ini sudah siap diekspor ke PDF.\n🕒 20 Des 2026, 16:45 WIB"
        )

        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_1,
            listNotif
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val textView = view.findViewById<TextView>(android.R.id.text1)
                textView.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textView.setBackgroundColor(ContextCompat.getColor(context, R.color.white))
                textView.setPadding(36, 28, 36, 28)
                textView.textSize = 13.5f
                return view
            }
        }

        lvNotifikasi.adapter = adapter

        btnBack.setOnClickListener { finish() }
    }
}