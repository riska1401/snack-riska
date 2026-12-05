package com.example.ika_biskuat.network

import com.example.ika_biskuat.model.PupukModel
import com.example.ika_biskuat.model.TransaksiModel
import com.example.ika_biskuat.model.UserModel
import retrofit2.Call
import retrofit2.http.*

interface SupabaseApiService {

    // --- REGISTER & LOGIN (TABEL USERS) ---
    @POST("users")
    fun registerUser(@Body user: UserModel): Call<List<UserModel>>

    @GET("users")
    fun loginUser(
        @Query("email") emailFilter: String,
        @Query("password") passFilter: String
    ): Call<List<UserModel>>

    // --- CRUD 1: TABEL PUPUK ---
    @GET("pupuk?select=*&order=id.desc")
    fun getAllPupuk(): Call<List<PupukModel>>

    @POST("pupuk")
    fun createPupuk(@Body pupuk: PupukModel): Call<List<PupukModel>>

    @PATCH("pupuk")
    fun updatePupuk(@Query("id") idFilter: String, @Body pupuk: PupukModel): Call<List<PupukModel>>

    @DELETE("pupuk")
    fun deletePupuk(@Query("id") idFilter: String): Call<Void>

    // --- CRUD 2: TABEL TRANSAKSI ---
    @GET("transaksi?select=*&order=id.desc")
    fun getAllTransaksi(): Call<List<TransaksiModel>>

    @POST("transaksi")
    fun createTransaksi(@Body transaksi: TransaksiModel): Call<List<TransaksiModel>>

    @PATCH("transaksi")
    fun updateTransaksi(@Query("id") idFilter: String, @Body transaksi: TransaksiModel): Call<List<TransaksiModel>>

    @DELETE("transaksi")
    fun deleteTransaksi(@Query("id") idFilter: String): Call<Void>
}