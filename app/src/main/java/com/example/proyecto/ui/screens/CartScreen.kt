package com.example.proyecto.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.proyecto.data.model.CartItem   // ← importar
import com.example.proyecto.ui.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController,
    cartViewModel: CartViewModel = viewModel()
) {
    val cartItems by cartViewModel.cartItems.observeAsState(emptyList())
    val total by cartViewModel.total.observeAsState(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Canasta") },
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Atrás")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Tu canasta está vacía")
            }
        } else {
            Column(modifier = Modifier.padding(paddingValues)) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems) { item ->
                        CartItemRow(item, cartViewModel)
                        HorizontalDivider()   // ← reemplazar Divider()
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Total: S/ ${String.format("%.2f", total)}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Button(
                            onClick = { navController.navigate("payment") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Proceder al pago")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(item: CartItem, cartViewModel: CartViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(item.medicine.nombre, style = MaterialTheme.typography.titleMedium)
            Text("S/ ${item.medicine.precio} x ${item.quantity}")
            Text("Subtotal: S/ ${item.subtotal}", style = MaterialTheme.typography.bodySmall)
        }
        Row {
            IconButton(onClick = { cartViewModel.updateQuantity(item.medicine.id, item.quantity - 1) }) {
                Icon(Icons.Default.Remove, contentDescription = "Quitar")
            }
            Text("${item.quantity}", modifier = Modifier.padding(horizontal = 8.dp))
            IconButton(onClick = { cartViewModel.updateQuantity(item.medicine.id, item.quantity + 1) }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
            IconButton(onClick = { cartViewModel.removeFromCart(item.medicine.id) }) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
            }
        }
    }
}