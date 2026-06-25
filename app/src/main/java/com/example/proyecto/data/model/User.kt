package com.example.proyecto.data.model

data class User(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String   // ← String, no Int
)