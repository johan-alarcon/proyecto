package com.example.proyecto.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.model.ReportsResponse
import com.example.proyecto.data.model.VentaRequest
import com.example.proyecto.data.repository.SaleRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SalesViewModel : ViewModel() {
    private val repo = SaleRepository()
    private val TAG = "SalesViewModel"

    private val _isProcessing = MutableLiveData(false)
    val isProcessing: LiveData<Boolean> = _isProcessing

    private val _saleResult = MutableLiveData<Result<String>?>()
    val saleResult: LiveData<Result<String>?> = _saleResult

    private val _reports = MutableLiveData<ReportsResponse?>()
    val reports: LiveData<ReportsResponse?> = _reports

    private val _dailySales = MutableLiveData(DailySalesData(0, 0.0))
    val dailySales: LiveData<DailySalesData> = _dailySales

    init {
        Log.d(TAG, "Inicializando SalesViewModel")
        loadDailySales()
    }

    fun processSale(venta: VentaRequest) {
        viewModelScope.launch {
            _isProcessing.value = true
            Log.d(TAG, "Procesando venta: $venta")
            val response = repo.processSale(venta)
            Log.d(TAG, "Respuesta processSale: success=${response.success}, message=${response.message}")
            if (response.success) {
                _saleResult.value = Result.success(response.message ?: "Venta registrada")
                loadDailySales()
            } else {
                _saleResult.value = Result.failure(Exception(response.message ?: "Error"))
            }
            _isProcessing.value = false
        }
    }

    fun loadReports(startDate: String, endDate: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            Log.d(TAG, "Cargando reportes: $startDate - $endDate")
            val data = repo.getReports(startDate, endDate)
            Log.d(TAG, "Reportes recibidos: ventas=${data.ventas.size}, ingreso_total=${data.ingreso_total}")
            _reports.value = data
            _isProcessing.value = false
        }
    }

    fun loadDailySales() {
        viewModelScope.launch {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            Log.d(TAG, "Cargando ventas del día: $today")
            val response = repo.getReports(today, today)
            Log.d(TAG, "Ventas del día: total=${response.ventas.size}, ingresos=${response.ingreso_total}")
            response.ventas.forEach { venta ->
                Log.d(TAG, "Venta: ${venta.codigo_venta} - ${venta.total} - ${venta.fecha_venta}")
            }
            _dailySales.value = DailySalesData(
                totalVentas = response.ventas.size,
                ingresosTotales = response.ingreso_total
            )
        }
    }

    fun clearSaleResult() {
        _saleResult.value = null
    }
}

data class DailySalesData(
    val totalVentas: Int,
    val ingresosTotales: Double
)