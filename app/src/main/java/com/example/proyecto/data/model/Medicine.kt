package com.example.proyecto.data.model

data class Medicine(
    var id: Int = 0,
    val nombre: String,
    val categoria: String,
    val precio: Double,
    var stock: Int,
    val fecha_vencimiento: String,
    val descripcion: String = "",
    val costo_adquisicion: Double? = null,
    val imagen: String? = null  // ← NUEVO CAMPO PARA LA IMAGEN
)