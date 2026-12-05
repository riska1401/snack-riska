package com.example.ika_biskuat

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.ika_biskuat.databinding.ActivityAuthBinding
import com.example.ika_biskuat.model.UserModel
import com.example.ika_biskuat.network.SecurityHelper
import com.example.ika_biskuat.network.SupabaseClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val emailInput = binding.etUsername.text.toString().trim()
            val passwordInput = binding.etPassword.text.toString().trim()

            if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(this, "Email dan Password wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLogin.isEnabled = false
            binding.btnLogin.text = "Memeriksa..."

            val hashedPassword = SecurityHelper.hashSha256(passwordInput)

            // Wajib gunakan awalan "eq." untuk filter PostgREST Supabase
            SupabaseClient.apiService.loginUser("eq.$emailInput", "eq.$hashedPassword")
                .enqueue(object : Callback<List<UserModel>> {
                    override fun onResponse(call: Call<List<UserModel>>, response: Response<List<UserModel>>) {
                        binding.btnLogin.isEnabled = true
                        binding.btnLogin.text = "Login"

                        val userList = response.body()
                        if (response.isSuccessful && !userList.isNullOrEmpty()) {
                            val loggedInUser = userList[0]
                            val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
                            with(sharedPref.edit()) {
                                putBoolean("isLogin", true)
                                putString("username", loggedInUser.nama)
                                putString("user_email", loggedInUser.email)
                                apply()
                            }

                            Toast.makeText(this@AuthActivity, "Selamat Datang, ${loggedInUser.nama}!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@AuthActivity, BaseActivity::class.java))
                            finish()
                        } else {
                            AlertDialog.Builder(this@AuthActivity)
                                .setTitle("Login Gagal")
                                .setMessage("Email atau Password tidak ditemukan di database Supabase!")
                                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                                .show()
                        }
                    }

                    override fun onFailure(call: Call<List<UserModel>>, t: Throwable) {
                        binding.btnLogin.isEnabled = true
                        binding.btnLogin.text = "Login"
                        Toast.makeText(this@AuthActivity, "Error Jaringan: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })
        }

        binding.btnGoToRegister?.setOnClickListener {
            startActivity(Intent(this, RegisterGmailActivity::class.java))
        }
    }
}