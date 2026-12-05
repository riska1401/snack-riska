package com.example.ika_biskuat.report

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.InputType
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.databinding.FragmentReportBinding
import com.example.ika_biskuat.model.TransaksiModel
import com.example.ika_biskuat.network.SupabaseClient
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

        // Rapikan teks tanggal agar tidak nabrak badge "Siap Cetak"
        binding.tvSelectedDate.text = "Semua Periode"
        binding.tvSelectedDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)

        // Atur RecyclerView agar punya ruang aman di atas Bottom Navigation
        binding.rvLaporanTransaksi.apply {
            layoutManager = LinearLayoutManager(requireContext())
            clipToPadding = false
            setPadding(paddingLeft, paddingTop, paddingRight, 140)
        }

        loadTransaksiFromSupabase()

        binding.btnSelectDate.setOnClickListener {
            showDatePickerDialog()
        }

        binding.btnExportPdf.setOnClickListener {
            generatePdfReport()
        }
    }

    private fun loadTransaksiFromSupabase() {
        SupabaseClient.apiService.getAllTransaksi().enqueue(object : Callback<List<TransaksiModel>> {
            override fun onResponse(call: Call<List<TransaksiModel>>, response: Response<List<TransaksiModel>>) {
                if (!isAdded) return
                if (response.isSuccessful) {
                    allTransaksiList = response.body() ?: emptyList()
                    displayedList = allTransaksiList
                    bindRecyclerView(displayedList)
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

    private fun bindRecyclerView(list: List<TransaksiModel>) {
        binding.rvLaporanTransaksi.adapter = ReportAdapter(list) { transaksi ->
            val opsi = arrayOf("Edit Jumlah / Pembeli", "Hapus Transaksi")
            AlertDialog.Builder(requireContext())
                .setTitle("Transaksi: ${transaksi.nama_pupuk}")
                .setItems(opsi) { _, which ->
                    when (which) {
                        0 -> showEditTransaksiDialog(transaksi)
                        1 -> confirmDeleteTransaksi(transaksi)
                    }
                }
                .show()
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
                binding.tvSelectedDate.text = selectedDateStr
                displayedList = allTransaksiList.filter { it.tanggal == selectedDateStr }
                bindRecyclerView(displayedList)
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

        PdfExporter.exportToPdf(
            context = requireContext(),
            fileName = "Laporan_SEMAWIT_$selectedDateStr",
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