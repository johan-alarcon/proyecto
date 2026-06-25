package com.example.proyecto.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.model.Order
import com.example.proyecto.data.model.OrderDetailResponse
import com.example.proyecto.data.repository.OrderRepository
import kotlinx.coroutines.launch

class OrderViewModel : ViewModel() {
    private val repo = OrderRepository()

    private val _orders = MutableLiveData<List<Order>>()
    val orders: LiveData<List<Order>> = _orders

    private val _orderDetail = MutableLiveData<OrderDetailResponse?>()
    val orderDetail: LiveData<OrderDetailResponse?> = _orderDetail

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error


    private val _updateResult = MutableLiveData<Result<Boolean>?>()
    val updateResult: LiveData<Result<Boolean>?> = _updateResult

    fun updateOrderStatus(orderId: Int, nuevoEstado: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repo.updateOrderStatus(orderId, nuevoEstado)
                if (response.success) {
                    _updateResult.value = Result.success(true)
                    // Recargar pedidos para actualizar la lista
                    loadOrders()
                } else {
                    _updateResult.value = Result.failure(Exception(response.message ?: "Error"))
                }
            } catch (e: Exception) {
                _updateResult.value = Result.failure(e)
            }
            _isLoading.value = false
        }
    }

    fun clearUpdateResult() { _updateResult.value = null }
    fun loadOrders() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val list = repo.getOrders()
                _orders.value = list
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al cargar pedidos"
            }
            _isLoading.value = false
        }
    }

    fun loadOrderDetail(orderId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val detail = repo.getOrderDetails(orderId)
                _orderDetail.value = detail
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al cargar detalle"
            }
            _isLoading.value = false
        }
    }

    fun clearError() { _error.value = null }
}