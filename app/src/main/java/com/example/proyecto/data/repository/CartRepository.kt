package com.example.proyecto.data.repository

import com.example.proyecto.data.model.CartItem
import com.example.proyecto.data.model.Medicine

class CartRepository {
    private val cartItems = mutableListOf<CartItem>()

    fun getCartItems(): List<CartItem> = cartItems.toList()

    fun addToCart(medicine: Medicine, quantity: Int = 1) {
        val existing = cartItems.find { it.medicine.id == medicine.id }
        if (existing != null) {
            existing.quantity += quantity
        } else {
            cartItems.add(CartItem(medicine, quantity))
        }
    }

    fun removeFromCart(medicineId: Int) {
        cartItems.removeAll { it.medicine.id == medicineId }
    }

    fun updateQuantity(medicineId: Int, quantity: Int) {
        val item = cartItems.find { it.medicine.id == medicineId }
        if (item != null && quantity > 0) {
            item.quantity = quantity
        } else if (quantity <= 0) {
            removeFromCart(medicineId)
        }
    }

    fun clearCart() = cartItems.clear()
    fun getTotal(): Double = cartItems.sumOf { it.subtotal }
    fun getItemCount(): Int = cartItems.sumOf { it.quantity }
}