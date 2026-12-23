package com.example.ika_biskuat.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.ika_biskuat.AuthActivity
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.DeveloperActivity
import com.example.ika_biskuat.NotificationActivity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tombol Back -> Kembali ke tab Home
        binding.btnBack.setOnClickListener {
            (requireActivity() as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_home)
        }

        // Ikon Lonceng -> Buka NotificationActivity
        binding.btnNotification.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        // Menu Profil Developer -> DeveloperActivity
        binding.btnProfilDeveloper.setOnClickListener {
            startActivity(Intent(requireContext(), DeveloperActivity::class.java))
        }

        // Menu Logout dengan AlertDialog (hasSeenOnboarding tetap disimpan)
        binding.btnLogoutAkun.setOnClickListener {
            val sharedPref = requireContext().getSharedPreferences("SEMAWIT_PREF", Context.MODE_PRIVATE)
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Keluar")
                .setMessage("Apakah Anda yakin ingin keluar dari akun SEMAWIT?")
                .setPositiveButton("Keluar") { _, _ ->
                    val hasSeenOnboarding = sharedPref.getBoolean("hasSeenOnboarding", true)
                    sharedPref.edit()
                        .clear()
                        .putBoolean("hasSeenOnboarding", hasSeenOnboarding)
                        .apply()

                    val intent = Intent(requireContext(), AuthActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}