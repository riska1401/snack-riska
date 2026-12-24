package com.example.ika_biskuat.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.ika_biskuat.AuthActivity
import com.example.ika_biskuat.BaseActivity
import com.example.ika_biskuat.DeveloperActivity
import com.example.ika_biskuat.EditProfileActivity
import com.example.ika_biskuat.HelpActivity
import com.example.ika_biskuat.NotificationActivity
import com.example.ika_biskuat.R
import com.example.ika_biskuat.SecurityActivity
import com.example.ika_biskuat.SettingsActivity
import com.example.ika_biskuat.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val prefsName = "user_pref"
    private val keyProfileName = "profile_name"
    private val keyProfileKebun = "profile_kebun"
    private val keyHasSeenOnboarding = "hasSeenOnboarding"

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

        binding.btnBack.setOnClickListener {
            (activity as? BaseActivity)?.setSelectedBottomNavItem(R.id.nav_home)
                ?: requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.btnNotification.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        binding.btnSecurity.setOnClickListener {
            startActivity(Intent(requireContext(), SecurityActivity::class.java))
        }

        binding.btnSetting.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        binding.btnHelp.setOnClickListener {
            startActivity(Intent(requireContext(), HelpActivity::class.java))
        }

        binding.btnProfilDeveloper.setOnClickListener {
            startActivity(Intent(requireContext(), DeveloperActivity::class.java))
        }

        binding.btnLogoutAkun.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    override fun onResume() {
        super.onResume()
        val prefs = requireContext().getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val savedName = prefs.getString(keyProfileName, null)
        if (!savedName.isNullOrBlank()) {
            binding.tvProfileName.text = savedName
        }
        val savedKebun = prefs.getString(keyProfileKebun, null)
        if (!savedKebun.isNullOrBlank()) {
            binding.tvProfileId.text = "ID: 25030024 • $savedKebun"
        }
    }

    private fun showLogoutConfirmation() {
        val prefs = requireContext().getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Keluar")
            .setMessage("Apakah Anda yakin ingin keluar dari akun SEMAWIT?")
            .setPositiveButton("Ya, Keluar") { dialog, _ ->
                val hasSeenOnboarding = prefs.getBoolean(keyHasSeenOnboarding, false)
                prefs.edit()
                    .remove("isLogin")
                    .remove("username")
                    .remove("user_email")
                    .putBoolean(keyHasSeenOnboarding, hasSeenOnboarding)
                    .apply()

                Toast.makeText(requireContext(), "Berhasil Logout", Toast.LENGTH_SHORT).show()
                dialog.dismiss()

                val intent = Intent(requireContext(), AuthActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}