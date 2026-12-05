package com.example.ika_biskuat.transaction

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.databinding.FragmentTransactionBinding
import com.example.ika_biskuat.model.PupukModel
import com.example.ika_biskuat.model.TransaksiModel
import com.example.ika_biskuat.network.SupabaseClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionFragment : Fragment() {

    private var _binding: FragmentTransactionBinding? = null
    private val binding get() = _binding!!
    private var daftarPupuk: List<PupukModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_home)
        }

        // Load data pupuk dari Supabase (READ)
        loadPupukFromSupabase()

        // Tombol Tambah Katalog Pupuk Baru (CREATE)
        binding.btnAddMorePupuk.text = "+ Tambah Pupuk"
        binding.btnAddMorePupuk.maxLines = 1
        binding.btnAddMorePupuk.setOnClickListener {
            showFormPupukDialog(null)
        }

        // Klik Biasa: Ajukan Penukaran / Buat Transaksi Baru (CREATE ke tabel transaksi)
        binding.gridViewPupuk.setOnItemClickListener { _, _, position, _ ->
            val terpilih = daftarPupuk[position]
            showTukarPupukDialog(terpilih)
        }

        // Tekan Lama (Long Click): Menu Edit / Hapus Pupuk (UPDATE & DELETE tabel pupuk)
        binding.gridViewPupuk.setOnItemLongClickListener { _, _, position, _ ->
            val terpilih = daftarPupuk[position]
            val opsi = arrayOf("Edit Data Pupuk", "Hapus Pupuk")
            AlertDialog.Builder(requireContext())
                .setTitle(terpilih.nama_pupuk)
                .setItems(opsi) { _, which ->
                    when (which) {
                        0 -> showFormPupukDialog(terpilih)
                        1 -> confirmDeletePupuk(terpilih)
                    }
                }
                .show()
            true
        }
    }

    private fun loadPupukFromSupabase() {
        SupabaseClient.apiService.getAllPupuk().enqueue(object : Callback<List<PupukModel>> {
            override fun onResponse(call: Call<List<PupukModel>>, response: Response<List<PupukModel>>) {
                if (!isAdded) return
                if (response.isSuccessful) {
                    daftarPupuk = response.body() ?: emptyList()
                    binding.gridViewPupuk.adapter = PupukCustomAdapter(requireContext(), daftarPupuk)
                } else {
                    Toast.makeText(requireContext(), "Gagal memuat pupuk: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<PupukModel>>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "Error jaringan: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Dialog Create & Update Pupuk
    private fun showFormPupukDialog(existingPupuk: PupukModel?) {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 10)
        }

        val etNama = EditText(requireContext()).apply {
            hint = "Nama Pupuk (misal: Pupuk NPK)"
            setText(existingPupuk?.nama_pupuk ?: "")
        }
        val etKategori = EditText(requireContext()).apply {
            hint = "Kategori (misal: Pupuk Majemuk)"
            setText(existingPupuk?.kategori ?: "")
        }
        val etHarga = EditText(requireContext()).apply {
            hint = "Harga per sak (angka)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(existingPupuk?.harga?.toString() ?: "")
        }
        val etStok = EditText(requireContext()).apply {
            hint = "Stok tersedia (sak)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(existingPupuk?.stok?.toString() ?: "")
        }

        layout.addView(etNama)
        layout.addView(etKategori)
        layout.addView(etHarga)
        layout.addView(etStok)

        val isEdit = existingPupuk != null
        AlertDialog.Builder(requireContext())
            .setTitle(if (isEdit) "Edit Data Pupuk" else "Tambah Pupuk Baru")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = etNama.text.toString().trim()
                val kategori = etKategori.text.toString().trim()
                val harga = etHarga.text.toString().toIntOrNull() ?: 0
                val stok = etStok.text.toString().toIntOrNull() ?: 0

                if (nama.isEmpty() || kategori.isEmpty() || harga <= 0) {
                    Toast.makeText(requireContext(), "Isi data pupuk dengan lengkap!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val payload = PupukModel(
                    nama_pupuk = nama,
                    kategori = kategori,
                    harga = harga,
                    stok = stok,
                    deskripsi = "Katalog Resmi KUD SEMAWIT"
                )

                if (isEdit && existingPupuk?.id != null) {
                    SupabaseClient.apiService.updatePupuk("eq.${existingPupuk.id}", payload)
                        .enqueue(object : Callback<List<PupukModel>> {
                            override fun onResponse(call: Call<List<PupukModel>>, response: Response<List<PupukModel>>) {
                                Toast.makeText(requireContext(), "Pupuk berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                                loadPupukFromSupabase()
                            }
                            override fun onFailure(call: Call<List<PupukModel>>, t: Throwable) {
                                Toast.makeText(requireContext(), "Gagal update: ${t.message}", Toast.LENGTH_SHORT).show()
                            }
                        })
                } else {
                    SupabaseClient.apiService.createPupuk(payload)
                        .enqueue(object : Callback<List<PupukModel>> {
                            override fun onResponse(call: Call<List<PupukModel>>, response: Response<List<PupukModel>>) {
                                Toast.makeText(requireContext(), "Pupuk baru ditambahkan!", Toast.LENGTH_SHORT).show()
                                loadPupukFromSupabase()
                            }
                            override fun onFailure(call: Call<List<PupukModel>>, t: Throwable) {
                                Toast.makeText(requireContext(), "Gagal tambah: ${t.message}", Toast.LENGTH_SHORT).show()
                            }
                        })
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeletePupuk(pupuk: PupukModel) {
        val idPupuk = pupuk.id ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Pupuk")
            .setMessage("Yakin ingin menghapus ${pupuk.nama_pupuk} dari database?")
            .setPositiveButton("Hapus") { _, _ ->
                SupabaseClient.apiService.deletePupuk("eq.$idPupuk").enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        Toast.makeText(requireContext(), "Pupuk dihapus!", Toast.LENGTH_SHORT).show()
                        loadPupukFromSupabase()
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(requireContext(), "Gagal hapus: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // Dialog Transaksi Penebusan Pupuk -> Insert ke tabel 'transaksi'
    private fun showTukarPupukDialog(pupuk: PupukModel) {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val namaUser = sharedPref.getString("username", "Anggota KUD") ?: "Anggota KUD"

        val etJumlah = EditText(requireContext()).apply {
            hint = "Jumlah sak (misal: 2)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("1")
        }

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
            addView(etJumlah)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Penebusan ${pupuk.nama_pupuk}")
            .setMessage("Harga: Rp ${pupuk.harga} / sak\nMasukkan jumlah sak yang ingin ditebus:")
            .setView(container)
            .setPositiveButton("Proses Transaksi") { _, _ ->
                val qty = etJumlah.text.toString().toIntOrNull() ?: 1
                val totalHarga = qty * pupuk.harga
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                val transaksiBaru = TransaksiModel(
                    nama_pembeli = namaUser,
                    nama_pupuk = pupuk.nama_pupuk,
                    jumlah = qty,
                    total_harga = totalHarga,
                    tanggal = todayStr
                )

                SupabaseClient.apiService.createTransaksi(transaksiBaru)
                    .enqueue(object : Callback<List<TransaksiModel>> {
                        override fun onResponse(call: Call<List<TransaksiModel>>, response: Response<List<TransaksiModel>>) {
                            if (response.isSuccessful) {
                                Toast.makeText(requireContext(), "Transaksi tercatat di Laporan!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(requireContext(), "Gagal mencatat transaksi", Toast.LENGTH_SHORT).show()
                            }
                        }
                        override fun onFailure(call: Call<List<TransaksiModel>>, t: Throwable) {
                            Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}