package com.example.ika_biskuat.report

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.databinding.FragmentReportBinding
import java.util.Calendar

class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!

    private var selectedDateStr: String = "2026-10-16"
    private var reportList: List<ReportItem> = emptyList()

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

        binding.tvSelectedDate.text = selectedDateStr
        binding.rvLaporanTransaksi.layoutManager = LinearLayoutManager(requireContext())
        updateReportData()

        binding.btnSelectDate.setOnClickListener {
            showDatePickerDialog()
        }

        binding.btnExportPdf.setOnClickListener {
            generatePdfReport()
        }
    }

    private fun updateReportData() {
        reportList = listOf(
            ReportItem(selectedDateStr, "Panen TBS", "Blok A Utama", "2.500 Kg", isPengeluaran = false),
            ReportItem(selectedDateStr, "Pupuk NPK", "Subsidi KUD", "Rp 500.000", isPengeluaran = true),
            ReportItem(selectedDateStr, "Panen TBS", "Blok B", "1.800 Kg", isPengeluaran = false)
        )
        binding.rvLaporanTransaksi.adapter = ReportAdapter(reportList)
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                selectedDateStr = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
                binding.tvSelectedDate.text = selectedDateStr
                updateReportData()
                Toast.makeText(requireContext(), "Periode dipilih: $selectedDateStr", Toast.LENGTH_SHORT).show()
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun generatePdfReport() {
        val headers = listOf("Tanggal", "Kategori", "Keterangan", "Jumlah")
        val dataRows = reportList.map {
            listOf(it.tanggal, it.kategori, it.keterangan, it.jumlah)
        }

        PdfExporter.exportToPdf(
            context = requireContext(),
            fileName = "Laporan_SEMAWIT_$selectedDateStr",
            title = "LAPORAN KEBUN SEMAWIT ($selectedDateStr)",
            headers = headers,
            dataRows = dataRows
        )

        Toast.makeText(requireContext(), "PDF Berhasil Diekspor!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}