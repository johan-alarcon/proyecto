package com.example.proyecto.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import com.example.proyecto.MainActivity
import com.example.proyecto.ui.viewmodel.InventoryViewModel
import com.example.proyecto.ui.viewmodel.SalesViewModel
import com.example.proyecto.utils.SessionManager
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    navController: NavController,
    sessionManager: SessionManager,
    inventoryViewModel: InventoryViewModel = viewModel(),
    salesViewModel: SalesViewModel = viewModel()
) {
    val context = LocalContext.current
    val medicines by inventoryViewModel.medicines.observeAsState(emptyList())
    val dailySales by salesViewModel.dailySales.observeAsState()
    val totalProductos = medicines.size
    val stockBajo = medicines.count { it.stock < 5 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Administrador", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    TextButton(
                        onClick = {
                            sessionManager.clear()
                            val intent = Intent(context, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            context.startActivity(intent)
                        }
                    ) {
                        Text("Cerrar sesión", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { AdminCard("Agregar Producto", onClick = { navController.navigate("add_edit_medicine/0") }) }
                item { AdminCard("Editar Productos", onClick = { navController.navigate("inventory_list") }) }
                item { AdminCard("Crear Admin", onClick = { navController.navigate("register_admin") }) }
                item { AdminCard("Estadísticas", onClick = { navController.navigate("statistics") }) }
                // ✅ NUEVO BOTÓN PARA GESTIONAR PEDIDOS
                item { AdminCard("Gestionar Pedidos", onClick = { navController.navigate("admin_orders") }) }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Resumen del día", style = MaterialTheme.typography.titleMedium)
                    Text("Productos activos: $totalProductos")
                    Text("Ventas hoy: ${dailySales?.totalVentas ?: 0}")
                    Text("Ingresos: S/ ${String.format(Locale.getDefault(), "%.2f", dailySales?.ingresosTotales ?: 0.0)}")
                    if (stockBajo > 0) {
                        Text("⚠️ $stockBajo productos con stock bajo", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCard(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}