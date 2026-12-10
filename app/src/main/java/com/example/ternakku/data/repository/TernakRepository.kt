package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import org.json.JSONObject

class TernakRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    private fun parseError(errorBody: String?): String {
        return try {
            JSONObject(errorBody ?: "{}").optString("message", "Terjadi kesalahan pada server")
        } catch (e: Exception) {
            "Terjadi kesalahan koneksi"
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val res = api.login(LoginRequest(email, password))
            val token = res.body()?.token
            if (res.isSuccessful && !token.isNullOrEmpty()) {
                tokenManager.saveToken(token)
                Result.success(res.body()?.message ?: "Login berhasil")
            } else {
                Result.failure(Exception(parseError(res.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.message}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val res = api.register(RegisterRequest(username, email, password))
            if (res.isSuccessful) {
                Result.success(res.body()?.message ?: "Registrasi berhasil, silakan login")
            } else {
                Result.failure(Exception(parseError(res.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.message}"))
        }
    }

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val res = api.getAllHewan()
            if (res.isSuccessful) {
                Result.success(res.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(res.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.message}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val res = api.getHewanById(id)
            val data = res.body()?.data
            if (res.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseError(res.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail: ${e.message}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val res = api.createHewan(request)
            if (res.isSuccessful) {
                Result.success(res.body()?.message ?: "Data berhasil ditambahkan")
            } else {
                Result.failure(Exception(parseError(res.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah data: ${e.message}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val res = api.updateHewan(id, request)
            if (res.isSuccessful) {
                Result.success(res.body()?.message ?: "Data berhasil diperbarui")
            } else {
                Result.failure(Exception(parseError(res.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data: ${e.message}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val res = api.deleteHewan(id)
            if (res.isSuccessful) {
                Result.success(res.body()?.message ?: "Data berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(res.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data: ${e.message}"))
        }
    }

    fun logout() = tokenManager.clearToken()
    fun isLoggedIn(): Boolean = !tokenManager.getToken().isNullOrEmpty()
}