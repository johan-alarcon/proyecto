package com.example.proyecto.ui.screens
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.proyecto.ui.viewmodel.OrderViewModel
import com.example.proyecto.ui.theme.PrimaryTeal
import java.util.Locale

private val OrangeBar = Color(0xFFFF9800)
private val OrangeLight = Color(0xFFFFE0B2)
private val TealButton = PrimaryTeal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailAdminScreen(
    navController: NavController,
    orderId: Int,
    orderViewModel: OrderViewModel = viewModel()
) {
    val orderDetail by orderViewModel.orderDetail.observeAsState()
    val isLoading by orderViewModel.isLoading.observeAsState(false)
    val error by orderViewModel.error.observeAsState()
    val updateResult by orderViewModel.updateResult.observeAsState()
    var showDialog by remember { mutableStateOf(false) }
    var selectedEstado by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        orderViewModel.loadOrderDetail(orderId)
    }

    LaunchedEffect(updateResult) {
        updateResult?.let { result ->
            result.onSuccess {
                orderViewModel.clearUpdateResult()
                orderViewModel.loadOrderDetail(orderId)
                showDialog = false
            }
            result.onFailure { exception ->
                // Manejar error
                orderViewModel.clearUpdateResult()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detalle del Pedido",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrangeBar
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OrangeBar)
                    }
                }
                error != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Error: $error", color = MaterialTheme.colorScheme.error)
                        Button(onClick = { orderViewModel.loadOrderDetail(orderId) }) {
                            Text("Reintentar")
                        }
                    }
                }
                orderDetail == null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No se encontró el pedido")
                    }
                }
                else -> {
                    val detail = orderDetail!!

                    // Diálogo para cambiar estado
                    if (showDialog) {
                        AlertDialog(
                            onDismissRequest = { showDialog = false },
                            title = { Text("Cambiar estado del pedido") },
                            text = {
                                Column {
                                    Text("Selecciona el nuevo estado:")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Column {
                                        listOf("pendiente", "pagado", "enviado", "entregado", "cancelado").forEach { estado ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                                    .clickable {
                                                        selectedEstado = estado
                                                        showDialog = false
                                                        orderViewModel.updateOrderStatus(orderId, estado)
                                                    },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = selectedEstado == estado,
                                                    onClick = {
                                                        selectedEstado = estado
                                                        showDialog = false
                                                        orderViewModel.updateOrderStatus(orderId, estado)
                                                    }
                                                )
                                                Text(
                                                    estado.uppercase(),
                                                    modifier = Modifier.padding(start = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showDialog = false }) {
                                    Text("Cancelar")
                                }
                            }
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Cabecera
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Pedido #${detail.pedido.id}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OrangeBar
                                        )
                                        val estadoColor = when (detail.pedido.estado.lowercase()) {
                                            "entregado" -> Color(0xFF4CAF50)
                                            "pagado" -> Color(0xFF2196F3)
                                            "enviado" -> Color(0xFFFF9800)
                                            "pendiente" -> Color(0xFFFFC107)
                                            "cancelado" -> Color(0xFFF44336)
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = estadoColor.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                detail.pedido.estado.uppercase(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = estadoColor,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    // Botón cambiar estado
                                    Button(
                                        onClick = { showDialog = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TealButton,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Cambiar estado")
                                    }

                                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Receipt,
                                            contentDescription = "Código",
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Código: ${detail.pedido.codigo}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Text(
                                        "📅 ${detail.pedido.fecha}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        "👤 Usuario ID: ${detail.pedido.usuario_id}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        "Total: S/ ${String.format(Locale.getDefault(), "%.2f", detail.pedido.total)}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TealButton
                                    )
                                }
                            }
                        }

                        // Información de envío
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "📍 Información de envío",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = OrangeBar
                                    )
                                    Text(
                                        "Dirección: ${detail.pedido.direccion_entrega ?: "No especificada"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Payment,
                                            contentDescription = "Pago",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Método de pago: ${detail.pedido.metodo_pago ?: "N/A"}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        "📞 Teléfono: ${detail.pedido.telefono ?: "No especificado"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Productos
                        item {
                            Text(
                                "🛒 Productos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OrangeBar,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        items(detail.detalles) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            item.nombre ?: "Producto",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            "Cantidad: ${item.cantidad} x S/ ${String.format(Locale.getDefault(), "%.2f", item.precio_unitario)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    val subtotal = if (item.subtotal > 0) item.subtotal else item.cantidad * item.precio_unitario
                                    Text(
                                        "S/ ${String.format(Locale.getDefault(), "%.2f", subtotal)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TealButton
                                    )
                                }
                            }
                        }

                        // Resumen final
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = OrangeLight.copy(alpha = 0.3f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Total del pedido",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OrangeBar
                                    )
                                    Text(
                                        "S/ ${String.format(Locale.getDefault(), "%.2f", detail.pedido.total)}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OrangeBar
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}