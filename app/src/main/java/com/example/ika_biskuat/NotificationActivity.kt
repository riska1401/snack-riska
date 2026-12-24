package com.example.ika_biskuat

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView

class NotificationActivity : AppCompatActivity() {

    private enum class NotifType { PANEN, TUKAR, JADWAL, LAPORAN }

    private data class NotifItem(
        val judul: String,
        val pesan: String,
        val waktu: String,
        val type: NotifType,
        var isUnread: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        val btnBack = findViewById<ImageView>(R.id.btnBackNotif)
        val lvNotifikasi = findViewById<ListView>(R.id.lvNotifikasi)
        val tvBadgeUnread = findViewById<TextView>(R.id.tvBadgeUnread)
        val tvEmptyNotif = findViewById<TextView>(R.id.tvEmptyNotif)

        val listNotif = mutableListOf(
            NotifItem(
                judul = "Panen Blok A Utama",
                pesan = "Berhasil dicatat (2.500 Kg). Auto-split saldo pupuk & racun telah diperbarui.",
                waktu = "Hari ini, 14:20 WIB",
                type = NotifType.PANEN,
                isUnread = true
            ),
            NotifItem(
                judul = "Penukaran Disetujui",
                pesan = "Pengajuan penukaran 2 sak Pupuk NPK disetujui KUD Mitra.",
                waktu = "Hari ini, 09:15 WIB",
                type = NotifType.TUKAR,
                isUnread = true
            ),
            NotifItem(
                judul = "Jadwal Pemupukan",
                pesan = "Pengingat jadwal pemupukan semester II untuk Blok B Timur.",
                waktu = "Kemarin, 08:00 WIB",
                type = NotifType.JADWAL,
                isUnread = false
            ),
            NotifItem(
                judul = "Laporan Siap Ekspor",
                pesan = "Laporan keuangan bulan ini sudah siap diekspor ke PDF.",
                waktu = "20 Des 2026, 16:45 WIB",
                type = NotifType.LAPORAN,
                isUnread = false
            )
        )

        fun updateBadge() {
            val unreadCount = listNotif.count { it.isUnread }
            if (unreadCount > 0) {
                tvBadgeUnread.visibility = View.VISIBLE
                tvBadgeUnread.text = "$unreadCount Baru"
            } else {
                tvBadgeUnread.visibility = View.GONE
            }
        }

        updateBadge()
        tvEmptyNotif.visibility = if (listNotif.isEmpty()) View.VISIBLE else View.GONE

        val adapter = NotifAdapter(listNotif)
        lvNotifikasi.adapter = adapter

        lvNotifikasi.setOnItemClickListener { _, _, position, _ ->
            listNotif[position].isUnread = false
            updateBadge()
            adapter.notifyDataSetChanged()
        }

        btnBack.setOnClickListener { finish() }
    }

    private inner class NotifAdapter(
        private val items: List<NotifItem>
    ) : BaseAdapter() {

        override fun getCount(): Int = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(parent.context)
                .inflate(R.layout.item_notifikasi, parent, false)

            val item = items[position]
            val cardIcon = view.findViewById<MaterialCardView>(R.id.cardIconNotif)
            val ivIcon = view.findViewById<ImageView>(R.id.ivIconNotif)
            val tvJudul = view.findViewById<TextView>(R.id.tvJudulNotif)
            val tvPesan = view.findViewById<TextView>(R.id.tvPesanNotif)
            val tvWaktu = view.findViewById<TextView>(R.id.tvWaktuNotif)
            val dotUnread = view.findViewById<View>(R.id.viewUnreadDot)

            tvJudul.text = item.judul
            tvPesan.text = item.pesan
            tvWaktu.text = item.waktu
            dotUnread.visibility = if (item.isUnread) View.VISIBLE else View.GONE

            val green = ContextCompat.getColor(parent.context, R.color.semawit_green)
            when (item.type) {
                NotifType.PANEN -> {
                    cardIcon.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
                    ivIcon.setImageResource(android.R.drawable.ic_menu_sort_by_size)
                    ivIcon.imageTintList = ColorStateList.valueOf(green)
                }
                NotifType.TUKAR -> {
                    cardIcon.setCardBackgroundColor(Color.parseColor("#FFF8E1"))
                    ivIcon.setImageResource(android.R.drawable.ic_menu_agenda)
                    ivIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#B27B00"))
                }
                NotifType.JADWAL -> {
                    cardIcon.setCardBackgroundColor(Color.parseColor("#E3F2FD"))
                    ivIcon.setImageResource(android.R.drawable.ic_menu_my_calendar)
                    ivIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#1565C0"))
                }
                NotifType.LAPORAN -> {
                    cardIcon.setCardBackgroundColor(Color.parseColor("#EDE7F6"))
                    ivIcon.setImageResource(android.R.drawable.ic_menu_save)
                    ivIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#5E35B1"))
                }
            }

            return view
        }
    }
}