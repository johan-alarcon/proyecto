package com.example.proyecto.data.api

import com.example.proyecto.data.model.*
import retrofit2.http.*

interface ApiService {
    @POST("login.php")
    @Headers("Content-Type: application/json")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("register.php")
    @Headers("Content-Type: application/json")
    suspend fun register(@Body request: RegisterRequest): SimpleResponse

    @POST("register_admin.php")
    @Headers("Content-Type: application/json")
    suspend fun registerAdmin(@Body request: RegisterAdminRequest): SimpleResponse

    @GET("medicamentos.php")
    suspend fun getMedicamentos(): List<Medicine>

    @POST("medicamentos.php")
    @Headers("Content-Type: application/json")
    suspend fun addMedicine(@Body medicine: Medicine): SimpleResponse

    @PUT("medicamentos.php")
    @Headers("Content-Type: application/json")
    suspend fun updateMedicine(@Body medicine: Medicine): SimpleResponse

    @DELETE("medicamentos.php")
    @Headers("Content-Type: application/json")
    suspend fun deleteMedicine(@Body idRequest: IdRequest): SimpleResponse
}

// Data classes
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val success: Boolean, val message: String? = null, val user: User? = null)
data class RegisterRequest(val nombre: String, val email: String, val password: String)
data class RegisterAdminRequest(val nombre: String, val email: String, val password: String, val codigo_secreto: String)
data class SimpleResponse(val success: Boolean, val message: String? = null, val error: String? = null, val id: Int? = null)
data class IdRequest(val id: Int)