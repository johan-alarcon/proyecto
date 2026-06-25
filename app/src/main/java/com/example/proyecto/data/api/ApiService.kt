package com.example.proyecto.data.api

import com.example.proyecto.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*
import com.example.proyecto.data.model.Order
import com.example.proyecto.data.model.OrderDetailResponse

interface ApiService {

    // ==================== AUTENTICACIÓN ====================
    @POST("login.php")
    @Headers("Content-Type: application/json")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("register.php")
    @Headers("Content-Type: application/json")
    suspend fun register(@Body request: RegisterRequest): SimpleResponse

    @POST("register_admin.php")
    @Headers("Content-Type: application/json")
    suspend fun registerAdmin(@Body request: RegisterAdminRequest): SimpleResponse

    // ==================== MEDICAMENTOS ====================
    @GET("medicamentos.php")
    suspend fun getMedicamentos(): List<Medicine>

    @POST("medicamentos.php")
    @Headers("Content-Type: application/json")
    suspend fun addMedicine(@Body medicine: Medicine): SimpleResponse

    @PUT("medicamentos.php")
    @Headers("Content-Type: application/json")
    suspend fun updateMedicine(@Body medicine: Medicine): SimpleResponse

    @DELETE("medicamentos.php")
    suspend fun deleteMedicine(@Query("id") id: Int): SimpleResponse

    // ==================== MEDICAMENTOS CON IMAGEN ====================
    @Multipart
    @POST("medicamentos.php")
    suspend fun addMedicineWithImage(
        @Part("nombre") nombre: RequestBody,
        @Part("categoria") categoria: RequestBody,
        @Part("precio") precio: RequestBody,
        @Part("stock") stock: RequestBody,
        @Part("fecha_vencimiento") fechaVencimiento: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("costo_adquisicion") costoAdquisicion: RequestBody?,
        @Part imagen: MultipartBody.Part?
    ): SimpleResponse

    @Multipart
    @POST("medicamentos.php")
    suspend fun updateMedicineWithImage(
        @Part("_method") method: RequestBody,
        @Part("id") id: RequestBody,
        @Part("nombre") nombre: RequestBody,
        @Part("categoria") categoria: RequestBody,
        @Part("precio") precio: RequestBody,
        @Part("stock") stock: RequestBody,
        @Part("fecha_vencimiento") fechaVencimiento: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("costo_adquisicion") costoAdquisicion: RequestBody?,
        @Part("imagen_existente") imagenExistente: RequestBody?,
        @Part imagen: MultipartBody.Part?
    ): SimpleResponse

    // ==================== CARRITO ====================
    @GET("carrito.php")
    suspend fun getCart(): List<CartItem>

    @POST("carrito.php")
    @Headers("Content-Type: application/json")
    suspend fun addToCart(@Body cartRequest: CartRequest): SimpleResponse

    @PUT("carrito.php")
    @Headers("Content-Type: application/json")
    suspend fun updateCartItem(@Body updateRequest: UpdateCartRequest): SimpleResponse

    @DELETE("carrito.php")
    @Headers("Content-Type: application/json")
    suspend fun removeCartItem(@Body itemIdRequest: IdRequest): SimpleResponse

    // ==================== PEDIDOS ====================
    @GET("pedidos.php")
    suspend fun getOrders(): List<Order>

    @GET("pedidos.php")
    suspend fun getOrderDetails(@Query("id") orderId: Int): OrderDetailResponse

    @POST("pedidos.php")
    @Headers("Content-Type: application/json")
    suspend fun createOrder(@Body orderRequest: OrderRequest): SimpleResponse

    // ==================== VENTAS ====================
    @POST("procesar_venta.php")
    @Headers("Content-Type: application/json")
    suspend fun procesarVenta(@Body venta: VentaRequest): Response<SimpleResponse>

    @GET("reportes.php")
    suspend fun getReportes(
        @Query("fecha_inicio") fechaInicio: String,
        @Query("fecha_fin") fechaFin: String
    ): Response<ReportsResponse>

    @GET("reporte_ventas.php")
    suspend fun getSalesReport(): SalesReportResponse

    @GET("catalogo.php")
    suspend fun getCatalogo(): List<Medicine>
    // ==================== PEDIDOS ====================
    @POST("actualizar_estado.php")
    @Headers("Content-Type: application/json")
    suspend fun actualizarEstado(@Body request: UpdateEstadoRequest): SimpleResponse

}

// ==================== DATA CLASSES ====================
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val success: Boolean, val message: String? = null, val user: User? = null)
data class RegisterRequest(val nombre: String, val email: String, val password: String)
data class RegisterAdminRequest(val nombre: String, val email: String, val password: String, val codigo_secreto: String)

data class SimpleResponse(val success: Boolean, val message: String? = null, val error: String? = null, val id: Int? = null)
data class IdRequest(val id: Int)

data class CartItem(
    val id: Int,
    val medicamento_id: Int,
    val nombre: String,
    val precio: Double,
    val cantidad: Int,
    val stock: Int,
    val categoria: String
)
data class CartRequest(val medicamento_id: Int, val cantidad: Int)
data class UpdateCartRequest(val item_id: Int, val cantidad: Int)

data class Order(
    val id: Int,
    val fecha: String,
    val total: Double,
    val estado: String,
    val direccion_envio: String?,
    val metodo_pago: String?
)
data class OrderDetailResponse(
    val success: Boolean,
    val pedido: Order,
    val detalles: List<OrderItem>
)
data class OrderItem(
    val id: Int,
    val medicamento_id: Int,
    val cantidad: Int,
    val precio_unitario: Double,
    val subtotal: Double,
    val nombre: String? = null
)
data class OrderRequest(val direccion: String, val metodo_pago: String)

data class SalesReportResponse(
    val success: Boolean,
    val ventas_diarias: List<VentaDiaria>,
    val top_productos: List<TopProducto>
)
data class VentaDiaria(val dia: String, val total_ventas: Int, val ingresos: Double)
data class TopProducto(val nombre: String, val unidades_vendidas: Int)
data class UpdateEstadoRequest(
    val id: Int,
    val estado: String
)