package com.example.proyecto.data.model

data class CartItem(
    val medicine: Medicine,
    var quantity: Int
) {
    val subtotal: Double get() = medicine.precio * quantity
}