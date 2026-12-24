package com.example.ika_biskuat.report

import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.databinding.FragmentReportBinding
import com.example.ika_biskuat.model.TransaksiModel
import com.example.ika_biskuat.network.SupabaseClient
import com.google.android.material.button.MaterialButton
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!

    private var selectedDateStr: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    private var isFilteredByDate: Boolean = false
    private var selectedCategory: String = "SEMUA" // SEMUA | PUPUK | RACUN
    private var allTransaksiList: List<TransaksiModel> = emptyList()
    private var displayedList: List<TransaksiModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_home)
        }

        binding.tvPeriode.text = "Semua Periode"

        binding.rvLaporan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            isNestedScrollingEnabled = false
            setHasFixedSize(false)
        }

        setupFilterButtons()
        loadTransaksiFromSupabase()

        binding.btnUbahPeriode.setOnClickListener {
            showDatePickerDialog()
        }

        binding.btnExportPdf.setOnClickListener {
            generatePdfReport()
        }
    }

    private fun setupFilterButtons() {
        val green = requireContext().getColor(R.color.semawit_green)
        val white = requireContext().getColor(R.color.white)

        fun updateChipStyles(active: String) {
            fun styleBtn(btn: MaterialButton, isActive: Boolean) {
                btn.backgroundTintList = ColorStateList.valueOf(if (isActive) green else white)
                btn.setTextColor(if (isActive) white else green)
            }
            styleBtn(binding.btnFilterSemuaLaporan, active == "SEMUA")
            styleBtn(binding.btnFilterPupukLaporan, active == "PUPUK")
            styleBtn(binding.btnFilterRacunLaporan, active == "RACUN")
        }

        updateChipStyles(selectedCategory)

        binding.btnFilterSemuaLaporan.setOnClickListener {
            selectedCategory = "SEMUA"
            updateChipStyles(selectedCategory)
            applyFilters()
        }
        binding.btnFilterPupukLaporan.setOnClickListener {
            selectedCategory = "PUPUK"
            updateChipStyles(selectedCategory)
            applyFilters()
        }
        binding.btnFilterRacunLaporan.setOnClickListener {
            selectedCategory = "RACUN"
            updateChipStyles(selectedCategory)
            applyFilters()
        }
    }

    private fun loadTransaksiFromSupabase() {
        SupabaseClient.apiService.getAllTransaksi().enqueue(object : Callback<List<TransaksiModel>> {
            override fun onResponse(call: Call<List<TransaksiModel>>, response: Response<List<TransaksiModel>>) {
                if (!isAdded) return
                if (response.isSuccessful) {
                    allTransaksiList = response.body() ?: emptyList()
                    applyFilters()
                } else {
                    Toast.makeText(requireContext(), "Gagal memuat laporan: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<TransaksiModel>>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "Error jaringan: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun applyFilters() {
        displayedList = allTransaksiList.filter { trx ->
            val matchDate = !isFilteredByDate || trx.tanggal == selectedDateStr
            val namaLower = trx.nama_pupuk.lowercase(Locale.getDefault())
            val matchCategory = when (selectedCategory) {
                "PUPUK" -> !namaLower.contains("racun") && !namaLower.contains("herbisida") && !namaLower.contains("pestisida")
                "RACUN" -> namaLower.contains("racun") || namaLower.contains("herbisida") || namaLower.contains("pestisida")
                else -> true
            }
            matchDate && matchCategory
        }
        bindRecyclerView(displayedList)
    }

    private fun bindRecyclerView(list: List<TransaksiModel>) {
        binding.rvLaporan.adapter = ReportAdapter(list) { transaksi ->
            val opsi = arrayOf(
                "Tampilkan QR Struk Penebusan",
                "Edit Jumlah / Pembeli",
                "Hapus Transaksi"
            )
            AlertDialog.Builder(requireContext())
                .setTitle("Transaksi: ${transaksi.nama_pupuk}")
                .setItems(opsi) { _, which ->
                    when (which) {
                        0 -> showQrStrukDialog(transaksi)
                        1 -> showEditTransaksiDialog(transaksi)
                        2 -> confirmDeleteTransaksi(transaksi)
                    }
                }
                .show()
        }
        binding.rvLaporan.requestLayout()
    }

    private fun showQrStrukDialog(transaksi: TransaksiModel) {
        val qrPayload = "SEMAWIT-KUD|TRX:#${transaksi.id ?: 0}|Pembeli:${transaksi.nama_pembeli}|Pupuk:${transaksi.nama_pupuk}|Qty:${transaksi.jumlah} sak|Total:Rp${transaksi.total_harga}|Tgl:${transaksi.tanggal}"
        val qrBitmap = createQrBitmap(qrPayload)

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 30, 40, 20)
        }

        val ivQr = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(520, 520)
            setImageBitmap(qrBitmap)
        }

        val tvInfo = TextView(requireContext()).apply {
            text = "Tunjukkan QR Code ini ke petugas gudang KUD saat pengambilan ${transaksi.nama_pupuk} (${transaksi.jumlah} sak)."
            gravity = Gravity.CENTER
            textSize = 12f
            setPadding(16, 20, 16, 0)
        }

        container.addView(ivQr)
        container.addView(tvInfo)

        AlertDialog.Builder(requireContext())
            .setTitle("QR Struk Penebusan #${transaksi.id ?: "-"}")
            .setView(container)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun createQrBitmap(text: String): Bitmap {
        val writer = QRCodeWriter()
        val matrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            500,
            500,
            mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        )
        return Bitmap.createBitmap(500, 500, Bitmap.Config.RGB_565).apply {
            for (x in 0 until 500) {
                for (y in 0 until 500) {
                    setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
        }
    }

    private fun showEditTransaksiDialog(transaksi: TransaksiModel) {
        val idTransaksi = transaksi.id ?: return
        val hargaSatuan = if (transaksi.jumlah > 0) transaksi.total_harga / transaksi.jumlah else transaksi.total_harga

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 10)
        }

        val etPembeli = EditText(requireContext()).apply {
            hint = "Nama Pembeli"
            setText(transaksi.nama_pembeli)
        }
        val etJumlah = EditText(requireContext()).apply {
            hint = "Jumlah Sak"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(transaksi.jumlah.toString())
        }

        layout.addView(etPembeli)
        layout.addView(etJumlah)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Transaksi #${transaksi.id}")
            .setView(layout)
            .setPositiveButton("Simpan Perubahan") { _, _ ->
                val pembeliBaru = etPembeli.text.toString().trim()
                val jumlahBaru = etJumlah.text.toString().toIntOrNull() ?: transaksi.jumlah
                val totalBaru = jumlahBaru * hargaSatuan

                val updated = transaksi.copy(
                    nama_pembeli = pembeliBaru,
                    jumlah = jumlahBaru,
                    total_harga = totalBaru
                )

                SupabaseClient.apiService.updateTransaksi("eq.$idTransaksi", updated)
                    .enqueue(object : Callback<List<TransaksiModel>> {
                        override fun onResponse(call: Call<List<TransaksiModel>>, response: Response<List<TransaksiModel>>) {
                            Toast.makeText(requireContext(), "Transaksi diperbarui!", Toast.LENGTH_SHORT).show()
                            loadTransaksiFromSupabase()
                        }

                        override fun onFailure(call: Call<List<TransaksiModel>>, t: Throwable) {
                            Toast.makeText(requireContext(), "Gagal update: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeleteTransaksi(transaksi: TransaksiModel) {
        val idTransaksi = transaksi.id ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Riwayat Transaksi")
            .setMessage("Hapus transaksi ${transaksi.nama_pupuk} atas nama ${transaksi.nama_pembeli}?")
            .setPositiveButton("Hapus") { _, _ ->
                SupabaseClient.apiService.deleteTransaksi("eq.$idTransaksi").enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        Toast.makeText(requireContext(), "Transaksi berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        loadTransaksiFromSupabase()
                    }

                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(requireContext(), "Gagal hapus: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                selectedDateStr = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
                isFilteredByDate = true
                binding.tvPeriode.text = selectedDateStr
                applyFilters()
                Toast.makeText(requireContext(), "Menampilkan tanggal: $selectedDateStr", Toast.LENGTH_SHORT).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun generatePdfReport() {
        if (displayedList.isEmpty()) {
            Toast.makeText(requireContext(), "Tidak ada data transaksi untuk diekspor!", Toast.LENGTH_SHORT).show()
            return
        }

        val headers = listOf("Tanggal", "Pupuk", "Pembeli & Qty", "Total Harga")
        val dataRows = displayedList.map {
            listOf(it.tanggal, it.nama_pupuk, "${it.nama_pembeli} (${it.jumlah} sak)", "Rp ${it.total_harga}")
        }

        val labelPeriode = if (isFilteredByDate) selectedDateStr else "Semua"
        PdfExporter.exportToPdf(
            context = requireContext(),
            fileName = "Laporan_SEMAWIT_$labelPeriode",
            title = "LAPORAN TRANSAKSI PUPUK KUD SEMAWIT",
            headers = headers,
            dataRows = dataRows
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}