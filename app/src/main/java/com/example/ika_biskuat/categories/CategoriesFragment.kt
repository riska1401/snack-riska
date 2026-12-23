package com.example.ika_biskuat.categories

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.DataLahanActivity
import com.example.ika_biskuat.InputPanenActivity
import com.example.ika_biskuat.NotificationActivity
import com.example.ika_biskuat.Onboarding1Activity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.WebActivity
import com.example.ika_biskuat.databinding.FragmentCategoriesBinding

class CategoriesFragment : Fragment() {

    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!
    private var panenPhotoUri: Uri? = null

    private val panenCameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            panenPhotoUri?.let { uri ->
                context?.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri))
                showPreviewFotoPanenDialog(uri)
            }
        }
    }

    private val panenPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            captureFotoPanen()
        } else {
            Toast.makeText(requireContext(), "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Input Panen -> Buka InputPanenActivity (Form + Auto-Splitting)
        binding.btnInputPanen.setOnClickListener {
            startActivity(Intent(requireContext(), InputPanenActivity::class.java))
        }

        // 2. Onboarding / Panduan App
        binding.btnToOnboarding.setOnClickListener {
            startActivity(Intent(requireContext(), Onboarding1Activity::class.java))
        }

        // 3. KUD Mitra / WebActivity
        binding.btnToWeb.setOnClickListener {
            startActivity(Intent(requireContext(), WebActivity::class.java))
        }

        // 4. Catalog Pupuk -> Pindah ke tab Transaksi (TransactionFragment)
        binding.btnToDetail.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_transaction)
        }

        // 5. Data Lahan -> Buka DataLahanActivity (ListView)
        binding.btnDataLahan.setOnClickListener {
            startActivity(Intent(requireContext(), DataLahanActivity::class.java))
        }

        // 6. Tombol More -> Kamera Dokumentasi Timbangan TBS
        binding.btnMoreCategories.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                captureFotoPanen()
            } else {
                panenPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        // 7. Tombol Lonceng -> Buka NotificationActivity (ListView)
        binding.btnNotification.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        // 8. Tombol Back Kembali ke Home
        binding.btnBack.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_home)
        }
    }

    private fun captureFotoPanen() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "SEMAWIT_PANEN_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/SemawitPanen")
        }
        panenPhotoUri = requireContext().contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, panenPhotoUri)
        panenCameraLauncher.launch(intent)
    }

    private fun showPreviewFotoPanenDialog(uri: Uri) {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 30, 40, 10)
        }
        val ivFoto = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 500)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageURI(uri)
        }
        val tvKet = TextView(requireContext()).apply {
            text = "Bukti foto timbangan TBS tersimpan di Galeri (Pictures/SemawitPanen)."
            textSize = 12f
            setPadding(0, 16, 0, 0)
        }
        container.addView(ivFoto)
        container.addView(tvKet)

        AlertDialog.Builder(requireContext())
            .setTitle("Dokumentasi Panen TBS Berhasil")
            .setView(container)
            .setPositiveButton("Selesai", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}