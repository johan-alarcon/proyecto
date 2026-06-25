package com.example.proyecto.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.proyecto.data.model.CartItem
import com.example.proyecto.data.model.Medicine
import com.example.proyecto.data.repository.CartRepository

class CartViewModel : ViewModel() {
    private val repo = CartRepository()

    private val _cartItems = MutableLiveData(repo.getCartItems())
    val cartItems: LiveData<List<CartItem>> = _cartItems

    private val _total = MutableLiveData(repo.getTotal())
    val total: LiveData<Double> = _total

    private val _itemCount = MutableLiveData(repo.getItemCount())
    val itemCount: LiveData<Int> = _itemCount

    fun addToCart(medicine: Medicine, quantity: Int = 1) {
        repo.addToCart(medicine, quantity)
        updateState()
    }

    fun removeFromCart(medicineId: Int) {
        repo.removeFromCart(medicineId)
        updateState()
    }

    fun updateQuantity(medicineId: Int, quantity: Int) {
        repo.updateQuantity(medicineId, quantity)
        updateState()
    }

    fun clearCart() {
        repo.clearCart()
        updateState()
    }

    private fun updateState() {
        _cartItems.value = repo.getCartItems()
        _total.value = repo.getTotal()
        _itemCount.value = repo.getItemCount()
    }
}