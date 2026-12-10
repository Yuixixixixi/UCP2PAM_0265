package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val message: String? = null,
    val token: String? = null
)

data class Hewan(
    val id: Int = 0,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<Hewan> = emptyList()
)

data class HewanSingleResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: Hewan? = null
)

data class BaseResponse(
    val success: Boolean = false,
    val message: String? = null
)