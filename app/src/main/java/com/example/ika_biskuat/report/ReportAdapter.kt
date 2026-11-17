package com.example.ika_biskuat.report

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.ika_biskuat.R
import com.google.android.material.card.MaterialCardView

data class ReportItem(
    val tanggal: String,
    val kategori: String,
    val keterangan: String,
    val jumlah: String,
    val isPengeluaran: Boolean = false
)

class ReportAdapter(
    private val items: List<ReportItem>
) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardIconBg: MaterialCardView = view.findViewById(R.id.cardIconBg)
        val ivIcon: ImageView = view.findViewById(R.id.ivReportIcon)
        val tvKategori: TextView = view.findViewById(R.id.tvReportKategori)
        val tvKeterangan: TextView = view.findViewById(R.id.tvReportKeterangan)
        val tvJumlah: TextView = view.findViewById(R.id.tvReportJumlah)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report_transaksi, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.tvKategori.text = item.kategori
        holder.tvKeterangan.text = "${item.keterangan} • ${item.tanggal}"
        holder.tvJumlah.text = item.jumlah

        if (item.isPengeluaran) {
            holder.cardIconBg.setCardBackgroundColor(ContextCompat.getColor(context, R.color.gold_tile_bg))
            holder.ivIcon.setImageResource(android.R.drawable.ic_menu_sort_by_size)
            holder.tvJumlah.setTextColor(ContextCompat.getColor(context, R.color.blue_icon_bg))
        } else {
            holder.cardIconBg.setCardBackgroundColor(ContextCompat.getColor(context, R.color.semawit_green))
            holder.ivIcon.setImageResource(android.R.drawable.ic_menu_today)
            holder.tvJumlah.setTextColor(ContextCompat.getColor(context, R.color.semawit_green))
        }
    }

    override fun getItemCount(): Int = items.size
}