package com.example.ika_biskuat.categories

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.DataLahanActivity
import com.example.ika_biskuat.DeveloperActivity
import com.example.ika_biskuat.InputPanenActivity
import com.example.ika_biskuat.NotificationActivity
import com.example.ika_biskuat.Onboarding1Activity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.databinding.FragmentCategoriesBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.text.NumberFormat
import java.util.Locale

class CategoriesFragment : Fragment() {

    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Kembali ke Home
        binding.btnBack.setOnClickListener {
            (activity as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_home)
                ?: requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Notifikasi
        binding.btnNotification.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        // Input Panen
        binding.btnInputPanen.setOnClickListener {
            startActivity(Intent(requireContext(), InputPanenActivity::class.java))
        }

        // Data Lahan
        binding.btnDataLahan.setOnClickListener {
            startActivity(Intent(requireContext(), DataLahanActivity::class.java))
        }

        // KUD Mitra (Portal Web)
        binding.btnToWeb.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
            startActivity(intent)
        }

        // Katalog Pupuk & Racun (Tab Transaksi)
        binding.btnToDetail.setOnClickListener {
            (activity as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_transaction)
        }

        // Panduan App
        binding.btnToOnboarding.setOnClickListener {
            startActivity(Intent(requireContext(), Onboarding1Activity::class.java))
        }

        // Riwayat Panen -> Tab Laporan / Log Timbang
        binding.btnRiwayatPanen.setOnClickListener {
            val baseActivity = activity as? BaseActivity
            if (baseActivity != null) {
                baseActivity.setSelectedBottomNavItem(R.id.nav_report)
            } else {
                showRiwayatPanenDialog()
            }
        }

        // Lainnya -> Bottom Sheet menu pelengkap
        binding.btnMoreCategories.setOnClickListener {
            showMoreCategoriesBottomSheet()
        }
    }

    private fun showRiwayatPanenDialog() {
        val items = arrayOf(
            "20 Des 2026 • Blok A Utama — 1.200 kg (Auto-split aktif)",
            "05 Des 2026 • Blok B Timur — 950 kg (Auto-split aktif)",
            "18 Nov 2026 • Blok C Selatan — 1.450 kg (Auto-split aktif)"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Riwayat Panen (Log Timbang)")
            .setItems(items) { _, _ ->
                (activity as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_report)
            }
            .setPositiveButton("Buka Laporan") { _, _ ->
                (activity as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_report)
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun showMoreCategoriesBottomSheet() {
        val bottomSheet = BottomSheetDialog(requireContext())
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white))
            setPadding(48, 40, 48, 56)
        }

        val title = TextView(requireContext()).apply {
            text = "Menu Lainnya SEMAWIT"
            textSize = 16f
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        container.addView(title)

        fun addMenuItem(label: String, subtitle: String, onClick: () -> Unit) {
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                isClickable = true
                isFocusable = true
                val outValue = TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)
                setBackgroundResource(outValue.resourceId)
                setPadding(16, 24, 16, 24)
                setOnClickListener {
                    bottomSheet.dismiss()
                    onClick()
                }
            }
            val tvTitle = TextView(requireContext()).apply {
                text = label
                textSize = 14f
                setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
                setTypeface(typeface, Typeface.BOLD)
            }
            val tvSub = TextView(requireContext()).apply {
                text = subtitle
                textSize = 11.5f
                setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted))
            }
            row.addView(tvTitle)
            row.addView(tvSub)
            container.addView(row)
        }

        addMenuItem("Ekspor Laporan PDF", "Lihat rekap kas & unduh laporan") {
            (activity as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_report)
        }
        addMenuItem("Simulasi Auto-Split", "Cek pembagian 30% Pupuk, 10% Racun, 60% Bersih") {
            showAutoSplitSimulatorDialog()
        }
        addMenuItem("Riwayat Panen", "Log timbangan TBS terakhir") {
            showRiwayatPanenDialog()
        }
        addMenuItem("Tentang Aplikasi & Developer", "Informasi versi & tim SEMAWIT") {
            startActivity(Intent(requireContext(), DeveloperActivity::class.java))
        }

        bottomSheet.setContentView(container)
        bottomSheet.show()
    }

    private fun showAutoSplitSimulatorDialog() {
        val input = EditText(requireContext()).apply {
            hint = "Total hasil panen (Rp), mis. 10000000"
            inputType = InputType.TYPE_CLASS_NUMBER
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Simulasi Auto-Split")
            .setView(input)
            .setPositiveButton("Hitung") { _, _ ->
                val total = input.text.toString().toLongOrNull() ?: 0L
                if (total <= 0L) {
                    Toast.makeText(requireContext(), "Masukkan nominal valid", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val pupuk = (total * 0.30).toLong()
                val racun = (total * 0.10).toLong()
                val bersih = total - pupuk - racun

                AlertDialog.Builder(requireContext())
                    .setTitle("Hasil Auto-Split")
                    .setMessage(
                        "Pupuk (30%): Rp ${formatRupiah(pupuk)}\n" +
                                "Racun (10%): Rp ${formatRupiah(racun)}\n" +
                                "Bersih (60%): Rp ${formatRupiah(bersih)}"
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun formatRupiah(value: Long): String {
        return NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}