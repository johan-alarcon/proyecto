package com.example.proyecto.data.repository

import com.example.proyecto.data.api.RetrofitInstance
import com.example.proyecto.data.api.SimpleResponse
import com.example.proyecto.data.model.ReportsResponse
import com.example.proyecto.data.model.VentaRequest

class SaleRepository {

    suspend fun processSale(venta: VentaRequest): SimpleResponse {
        return try {
            val response = RetrofitInstance.api.procesarVenta(venta)
            if (response.isSuccessful) {
                response.body() ?: SimpleResponse(success = false, message = "Respuesta vacía")
            } else {
                SimpleResponse(success = false, message = "Error HTTP ${response.code()}")
            }
        } catch (e: Exception) {
            SimpleResponse(success = false, message = e.message ?: "Error desconocido")
        }
    }

    suspend fun getReports(startDate: String, endDate: String): ReportsResponse {
        return try {
            val response = RetrofitInstance.api.getReportes(startDate, endDate)
            if (response.isSuccessful) {
                response.body() ?: ReportsResponse(emptyList(), 0.0, 0)
            } else {
                ReportsResponse(emptyList(), 0.0, 0)
            }
        } catch (e: Exception) {
            ReportsResponse(emptyList(), 0.0, 0)
        }
    }
}