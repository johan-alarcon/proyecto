package com.example.proyecto.data.repository

import com.example.proyecto.data.api.*
import com.example.proyecto.data.model.*
class AuthRepository {
    suspend fun login(email: String, password: String): LoginResponse =
        RetrofitInstance.api.login(LoginRequest(email, password))

    suspend fun register(nombre: String, email: String, password: String): SimpleResponse =
        RetrofitInstance.api.register(RegisterRequest(nombre, email, password))

    suspend fun registerAdmin(nombre: String, email: String, password: String, codigo: String): SimpleResponse =
        RetrofitInstance.api.registerAdmin(RegisterAdminRequest(nombre, email, password, codigo))
}