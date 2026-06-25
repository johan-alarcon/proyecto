package com.example.proyecto.data.repository

import com.example.proyecto.data.api.RetrofitInstance
import com.example.proyecto.data.model.Order
import com.example.proyecto.data.model.OrderDetailResponse
import com.example.proyecto.data.api.SimpleResponse
import com.example.proyecto.data.api.UpdateEstadoRequest
class OrderRepository {
    suspend fun getOrders(): List<Order> {
        return RetrofitInstance.api.getOrders()
    }

    suspend fun getOrderDetails(orderId: Int): OrderDetailResponse {
        return RetrofitInstance.api.getOrderDetails(orderId)
    }
    suspend fun updateOrderStatus(orderId: Int, nuevoEstado: String): SimpleResponse {
        return RetrofitInstance.api.actualizarEstado(UpdateEstadoRequest(orderId, nuevoEstado))
    }
}