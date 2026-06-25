package com.example.proyecto.data.model

data class Order(
    val id: Int,
    val codigo: String,
    val usuario_id: Int,
    val total: Double,
    val metodo_pago: String,
    val direccion_entrega: String,
    val telefono: String,
    val fecha: String,
    val estado: String = "pendiente"  // ← Ahora se lee de la BD
)

data class OrderItem(
    val id: Int,
    val venta_id: Int,
    val medicamento_id: Int,
    val cantidad: Int,
    val precio_unitario: Double,
    val subtotal: Double,
    val nombre: String? = null
)

data class OrderDetailResponse(
    val success: Boolean,
    val pedido: Order,
    val detalles: List<OrderItem>
)