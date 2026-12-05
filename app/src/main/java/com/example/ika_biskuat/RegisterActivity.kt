package com.example.ika_biskuat

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.ika_biskuat.databinding.ActivityRegisterBinding
import com.example.ika_biskuat.model.UserModel
import com.example.ika_biskuat.network.SecurityHelper
import com.example.ika_biskuat.network.SupabaseClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val incomeEmail = intent.getStringExtra("EXTRA_EMAIL") ?: ""
        binding.etRegEmail.setText(incomeEmail)

        binding.btnRegisterSubmit.setOnClickListener {
            val name = binding.etRegName.text.toString().trim()
            val email = binding.etRegEmail.text.toString().trim()
            val noHpAtauUsername = binding.etRegUsername.text.toString().trim()
            val password = binding.etRegPassword.text.toString().trim()

            when {
                name.isEmpty() || email.isEmpty() || noHpAtauUsername.isEmpty() || password.isEmpty() -> {
                    showError("Semua field wajib diisi!")
                }
                password.length < 6 -> {
                    showError("Password minimal harus 6 karakter!")
                }
                else -> {
                    binding.btnRegisterSubmit.isEnabled = false
                    binding.btnRegisterSubmit.text = "Menyimpan..."

                    val hashedPassword = SecurityHelper.hashSha256(password)
                    val newUser = UserModel(
                        nama = name,
                        email = email,
                        password = hashedPassword,
                        username = noHpAtauUsername
                    )

                    SupabaseClient.apiService.registerUser(newUser).enqueue(object : Callback<List<UserModel>> {
                        override fun onResponse(call: Call<List<UserModel>>, response: Response<List<UserModel>>) {
                            binding.btnRegisterSubmit.isEnabled = true
                            binding.btnRegisterSubmit.text = "Daftar"

                            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                                val savedUser = response.body()!![0]
                                val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
                                with(sharedPref.edit()) {
                                    putString("reg_name", savedUser.nama)
                                    putString("reg_email", savedUser.email)
                                    apply()
                                }

                                Toast.makeText(this@RegisterActivity, "Registrasi ke Supabase Berhasil!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@RegisterActivity, RegisterSuccessActivity::class.java))
                                finish()
                            } else {
                                showError("Gagal mendaftar (Email mungkin sudah terdaftar). Kode: ${response.code()}")
                            }
                        }

                        override fun onFailure(call: Call<List<UserModel>>, t: Throwable) {
                            binding.btnRegisterSubmit.isEnabled = true
                            binding.btnRegisterSubmit.text = "Daftar"
                            showError("Koneksi ke Supabase gagal: ${t.message}")
                        }
                    })
                }
            }
        }
    }

    private fun showError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Validasi Gagal")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}