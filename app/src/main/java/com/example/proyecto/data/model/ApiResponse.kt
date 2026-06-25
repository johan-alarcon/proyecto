package com.example.proyecto.data.model

// Respuesta genérica para operaciones CRUD
data class ApiResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null,
    val id: Int? = null
)
/*data class SimpleResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null,
    val id: Int? = null
)*/