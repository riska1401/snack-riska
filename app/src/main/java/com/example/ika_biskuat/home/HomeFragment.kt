package com.example.ika_biskuat.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.NotificationActivity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ikon Lonceng -> Buka NotificationActivity
        binding.btnNotificationHome.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        // Menu Cepat 1: Tukar Pupuk -> Pindah ke tab Transaksi (Catalog Pupuk)
        binding.gridCardPupuk.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_transaction)
        }

        // Menu Cepat 2: Cetak PDF -> Pindah ke tab Laporan
        binding.gridCardLaporan.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_report)
        }

        // Menu Cepat 3: Fitur KUD -> Pindah ke tab Categories
        binding.gridCardKategori.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_categories)
        }

        // Menu Cepat 4: Profil Petani -> Pindah ke tab Profile
        binding.gridCardProfil.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_profile)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}