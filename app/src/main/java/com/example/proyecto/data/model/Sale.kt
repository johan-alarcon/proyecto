package com.example.proyecto.data.model

data class VentaRequest(
    val usuario_id: Int,
    val total: Double,
    val metodo_pago: String,
    val direccion_entrega: String,
    val telefono: String,
    val items: List<VentaItemRequest>
)

data class VentaItemRequest(
    val medicamento_id: Int,
    val cantidad: Int,
    val precio_unitario: Double
)

data class ReportsResponse(
    val ventas: List<VentaResponse>,
    val ingreso_total: Double,
    val total_ventas: Int
)

data class VentaResponse(
    val id: Int,
    val codigo_venta: String,
    val usuario_id: Int,
    val total: Double,
    val metodo_pago: String,
    val direccion_entrega: String,
    val telefono: String,
    val fecha_venta: String
)