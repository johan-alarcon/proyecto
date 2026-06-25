package com.example.proyecto.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.proyecto.data.model.VentaItemRequest
import com.example.proyecto.data.model.VentaRequest
import com.example.proyecto.ui.viewmodel.CartViewModel
import com.example.proyecto.ui.viewmodel.SalesViewModel
import com.example.proyecto.utils.SessionManager
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    sessionManager: SessionManager,
    cartViewModel: CartViewModel = viewModel(),
    salesViewModel: SalesViewModel = viewModel()
) {
    val context = LocalContext.current
    val cartItems by cartViewModel.cartItems.observeAsState(emptyList())
    val total by cartViewModel.total.observeAsState(0.0)
    val isProcessing by salesViewModel.isProcessing.observeAsState(false)
    val saleResult by salesViewModel.saleResult.observeAsState()

    var selectedMethod by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val methods = listOf("Yape", "Plin", "Tarjeta débito/crédito", "Efectivo contra entrega")

    // Observar resultado
    LaunchedEffect(saleResult) {
        saleResult?.onSuccess { codigoVenta ->
            Toast.makeText(context, "Venta exitosa: $codigoVenta", Toast.LENGTH_SHORT).show()
            cartViewModel.clearCart()
            navController.navigate("confirmation/$codigoVenta/${total}") {
                popUpTo("payment") { inclusive = true }
            }
            salesViewModel.clearSaleResult()
        }
        saleResult?.onFailure { error ->
            Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            salesViewModel.clearSaleResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Método de Pago", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Resumen
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Resumen del pedido", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Total: S/ ${String.format(Locale.getDefault(), "%.2f", total)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Métodos de pago
            Text("Selecciona método de pago", style = MaterialTheme.typography.titleMedium)
            methods.forEach { method ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedMethod == method,
                        onClick = { selectedMethod = method }
                    )
                    Text(method, modifier = Modifier.padding(start = 8.dp))
                }
            }

            // Dirección y teléfono
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Dirección de entrega") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Teléfono") },
                modifier = Modifier.fillMaxWidth()
            )

            // Botón confirmar con depuración
            Button(
                onClick = {
                    // 1. Validaciones con Toasts
                    if (selectedMethod.isBlank()) {
                        Toast.makeText(context, "Selecciona un método de pago", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (address.isBlank()) {
                        Toast.makeText(context, "Dirección requerida", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (phone.isBlank()) {
                        Toast.makeText(context, "Teléfono requerido", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val user = sessionManager.getUser()
                    if (user == null) {
                        Toast.makeText(context, "Usuario no autenticado", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (cartItems.isEmpty()) {
                        Toast.makeText(context, "Carrito vacío", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    // 2. Construir venta
                    val items = cartItems.map {
                        VentaItemRequest(
                            medicamento_id = it.medicine.id,
                            cantidad = it.quantity,
                            precio_unitario = it.medicine.precio
                        )
                    }
                    val venta = VentaRequest(
                        usuario_id = user.id,
                        total = total,
                        metodo_pago = selectedMethod,
                        direccion_entrega = address,
                        telefono = phone,
                        items = items
                    )
                    // 3. Llamar al ViewModel
                    Toast.makeText(context, "Procesando pago...", Toast.LENGTH_SHORT).show()
                    salesViewModel.processSale(venta)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isProcessing,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Confirmar pago S/ ${String.format(Locale.getDefault(), "%.2f", total)}")
                }
            }
        }
    }
}