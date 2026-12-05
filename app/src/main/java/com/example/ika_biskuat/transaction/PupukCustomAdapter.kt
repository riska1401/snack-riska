package com.example.ika_biskuat.transaction

import android.content.Context
import android.text.TextUtils
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.ika_biskuat.R
import com.example.ika_biskuat.model.PupukModel
import java.text.NumberFormat
import java.util.Locale

class PupukCustomAdapter(
    private val context: Context,
    private val listPupuk: List<PupukModel>
) : BaseAdapter() {

    override fun getCount(): Int = listPupuk.size

    override fun getItem(position: Int): Any = listPupuk[position]

    override fun getItemId(position: Int): Long = (listPupuk[position].id ?: position).toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_pupuk_grid, parent, false)

        val item = listPupuk[position]
        val ivImage = view.findViewById<ImageView>(R.id.ivPupukImage)
        val tvNama = view.findViewById<TextView>(R.id.tvPupukNama)
        val tvHarga = view.findViewById<TextView>(R.id.tvPupukHarga)

        val formatRp = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }

        ivImage.setImageResource(R.drawable.logosemawit)

        // Rapikan tampilan kapsul nama pupuk agar 1 baris bersih & tidak terpotong
        tvNama.text = "${item.nama_pupuk} (${item.stok})"
        tvNama.maxLines = 1
        tvNama.ellipsize = TextUtils.TruncateAt.END
        tvNama.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        tvNama.setPadding(20, 10, 20, 10)
        tvNama.layoutParams = tvNama.layoutParams.apply {
            height = ViewGroup.LayoutParams.WRAP_CONTENT
        }

        tvHarga.text = "${formatRp.format(item.harga)} / sak"
        tvHarga.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)

        return view
    }
}