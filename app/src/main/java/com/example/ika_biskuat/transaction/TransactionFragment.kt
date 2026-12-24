package com.example.ika_biskuat.transaction

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.NotificationActivity
import com.example.ika_biskuat.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

data class PupukItem(
    val nama: String,
    val harga: String,
    val deskripsi: String,
    val kategori: String, // "PUPUK" atau "RACUN"
    val iconRes: Int
)

class TransactionFragment : Fragment() {

    private val semuaItem = listOf(
        // === KATEGORI PUPUK ===
        PupukItem(
            "Pupuk NPK",
            "Rp 450.000 / sak",
            "Kemasan 50 Kg. Pupuk majemuk 16-16-16 seimbang untuk menunjang pertumbuhan vegetatif dan bobot buah kelapa sawit.",
            "PUPUK",
            R.drawable.img_pupuk_npk
        ),
        PupukItem(
            "Pupuk Urea",
            "Rp 280.000 / sak",
            "Kemasan 50 Kg. Sumber nitrogen tinggi untuk mempercepat pertumbuhan daun dan batang kelapa sawit.",
            "PUPUK",
            R.drawable.img_pupuk_urea
        ),
        PupukItem(
            "Pupuk KCL / MOP",
            "Rp 420.000 / sak",
            "Kemasan 50 Kg. Meningkatkan kualitas, ukuran, dan rendemen minyak pada Tandan Buah Segar (TBS) sawit.",
            "PUPUK",
            R.drawable.img_pupuk_kcl
        ),
        PupukItem(
            "Pupuk Dolomit",
            "Rp 85.000 / sak",
            "Kemasan 50 Kg. Kapur pertanian untuk menetralkan keasaman tanah gambut dan menambah unsur magnesium.",
            "PUPUK",
            R.drawable.img_pupuk_dolomit
        ),
        PupukItem(
            "Pupuk Borate",
            "Rp 190.000 / sak",
            "Kemasan 25 Kg. Unsur mikro boron untuk mencegah daun keriting (hook leaf) dan meningkatkan pembentukan buah.",
            "PUPUK",
            R.drawable.img_pupuk_borate
        ),
        PupukItem(
            "Pupuk TSP / SP-36",
            "Rp 310.000 / sak",
            "Kemasan 50 Kg. Memperkuat perakaran dan membantu pematangan buah kelapa sawit secara merata.",
            "PUPUK",
            R.drawable.img_pupuk_tsp
        ),

        // === KATEGORI RACUN / HERBISIDA ===
        PupukItem(
            "Herbisida / Racun",
            "Rp 115.000 / liter",
            "Pengendali gulma sistemik efektif untuk menjaga kebersihan piringan dan jalur panen di kebun sawit.",
            "RACUN",
            R.drawable.img_racun_herbisida
        ),
        PupukItem(
            "Paraquat / Kontak",
            "Rp 95.000 / liter",
            "Racun rumput kontak kerja cepat untuk mengendalikan rumput liar di area gawangan dan pasar pikul.",
            "RACUN",
            R.drawable.img_racun_paraquat
        ),
        PupukItem(
            "Insektisida Ulat Api",
            "Rp 140.000 / botol",
            "Kemasan 500 ml. Pengendali hama ulat api dan ulat kantong agar daun sawit tetap produktif.",
            "RACUN",
            R.drawable.img_racun_ulat_api
        ),
        PupukItem(
            "Fungisida Ganoderma",
            "Rp 165.000 / botol",
            "Kemasan 1 liter. Membantu pencegahan dan pengendalian jamur busuk pangkal batang (Ganoderma).",
            "RACUN",
            R.drawable.img_racun_ganoderma
        )
    )

    private val listTampil = mutableListOf<PupukItem>()
    private lateinit var adapter: PupukGridAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_transaction, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnNotification = view.findViewById<MaterialCardView>(R.id.btnNotification)
        val btnFilterPupuk = view.findViewById<MaterialButton>(R.id.btnFilterPupuk)
        val btnFilterRacun = view.findViewById<MaterialButton>(R.id.btnFilterRacun)
        val gridViewPupuk = view.findViewById<GridView>(R.id.gridViewPupuk)
        val btnAddMorePupuk = view.findViewById<MaterialButton>(R.id.btnAddMorePupuk)

        // Kembali ke tab Home di BaseActivity
        btnBack.setOnClickListener {
            (activity as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_home)
                ?: requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Ikon Lonceng -> Buka NotificationActivity
        btnNotification.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        // Pasang Custom Adapter ke GridView
        adapter = PupukGridAdapter(listTampil)
        gridViewPupuk.adapter = adapter

        // Default tampilkan PUPUK saat pertama kali dibuka
        tampilkanKategori("PUPUK", btnFilterPupuk, btnFilterRacun)

        // Klik tombol filter Pupuk
        btnFilterPupuk.setOnClickListener {
            tampilkanKategori("PUPUK", btnFilterPupuk, btnFilterRacun)
        }

        // Klik tombol filter Racun
        btnFilterRacun.setOnClickListener {
            tampilkanKategori("RACUN", btnFilterPupuk, btnFilterRacun)
        }

        // Saat salah satu kartu diklik -> Munculkan BottomSheet
        gridViewPupuk.setOnItemClickListener { _, _, position, _ ->
            showDetailPupukBottomSheet(listTampil[position])
        }

        // Saat tombol "Ajukan Penukaran" di bawah GridView diklik
        btnAddMorePupuk.setOnClickListener {
            if (listTampil.isNotEmpty()) {
                showDetailPupukBottomSheet(listTampil[0])
            }
        }
    }

    private fun tampilkanKategori(
        kategori: String,
        btnPupuk: MaterialButton,
        btnRacun: MaterialButton
    ) {
        val warnaHijau = ContextCompat.getColor(requireContext(), R.color.semawit_green)
        val warnaPutih = ContextCompat.getColor(requireContext(), R.color.white)

        if (kategori == "PUPUK") {
            btnPupuk.backgroundTintList = ColorStateList.valueOf(warnaHijau)
            btnPupuk.setTextColor(warnaPutih)
            btnPupuk.strokeWidth = 0

            btnRacun.backgroundTintList = ColorStateList.valueOf(warnaPutih)
            btnRacun.setTextColor(warnaHijau)
            btnRacun.strokeColor = ColorStateList.valueOf(warnaHijau)
            btnRacun.strokeWidth = 3
        } else {
            btnRacun.backgroundTintList = ColorStateList.valueOf(warnaHijau)
            btnRacun.setTextColor(warnaPutih)
            btnRacun.strokeWidth = 0

            btnPupuk.backgroundTintList = ColorStateList.valueOf(warnaPutih)
            btnPupuk.setTextColor(warnaHijau)
            btnPupuk.strokeColor = ColorStateList.valueOf(warnaHijau)
            btnPupuk.strokeWidth = 3
        }

        listTampil.clear()
        listTampil.addAll(semuaItem.filter { it.kategori == kategori })
        adapter.notifyDataSetChanged()
    }

    private fun showDetailPupukBottomSheet(pupuk: PupukItem) {
        val bottomSheet = BottomSheetDialog(requireContext())
        val viewSheet = layoutInflater.inflate(R.layout.bottom_sheet_detail_pupuk, null)
        bottomSheet.setContentView(viewSheet)

        val tvNama = viewSheet.findViewById<TextView>(R.id.tvBsNamaPupuk)
        val tvHarga = viewSheet.findViewById<TextView>(R.id.tvBsHargaPupuk)
        val tvDeskripsi = viewSheet.findViewById<TextView>(R.id.tvBsDeskripsiPupuk)
        val btnTukar = viewSheet.findViewById<MaterialButton>(R.id.btnBsTukarSekarang)

        tvNama.text = pupuk.nama
        tvHarga.text = pupuk.harga
        tvDeskripsi.text = pupuk.deskripsi

        btnTukar.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Pengajuan penukaran ${pupuk.nama} terkirim ke KUD!",
                Toast.LENGTH_SHORT
            ).show()
            bottomSheet.dismiss()
        }

        bottomSheet.show()
    }

    private inner class PupukGridAdapter(
        private val items: List<PupukItem>
    ) : BaseAdapter() {

        override fun getCount(): Int = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val itemView = convertView ?: layoutInflater.inflate(
                R.layout.item_pupuk_grid,
                parent,
                false
            )

            val ivPupuk = itemView.findViewById<ImageView>(R.id.ivPupukImage)
            val tvHarga = itemView.findViewById<TextView>(R.id.tvPupukHarga)
            val tvNama = itemView.findViewById<TextView>(R.id.tvPupukNama)

            val item = items[position]
            ivPupuk.setImageResource(item.iconRes)
            tvHarga.text = item.harga
            tvNama.text = item.nama

            return itemView
        }
    }
}