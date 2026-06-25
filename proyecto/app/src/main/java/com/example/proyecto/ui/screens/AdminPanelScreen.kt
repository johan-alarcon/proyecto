package com.example.proyecto.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.proyecto.ui.viewmodel.InventoryViewModel

@Composable
fun AdminPanelScreen(
    navController: NavController,
    inventoryViewModel: InventoryViewModel = viewModel()
) {
    val medicines by inventoryViewModel.medicines.observeAsState(emptyList())
    val totalProductos = medicines.size
    val stockBajo = medicines.count { it.stock < 5 }
    val ventasHoy = 0 // Simulado
    val ingresosHoy = 0.0

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Panel Administrador", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { AdminCard("Agregar Producto", onClick = { navController.navigate("add_edit_medicine/0") }) }
            item { AdminCard("Editar Productos", onClick = { navController.navigate("inventory_list") }) }
            item { AdminCard("Crear Admin", onClick = { navController.navigate("register_admin") }) }
            item { AdminCard("Estadísticas", onClick = { navController.navigate("statistics") }) }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Resumen del día", style = MaterialTheme.typography.titleMedium)
                Text("Productos activos: $totalProductos")
                Text("Ventas hoy: $ventasHoy")
                Text("Ingresos: S/ ${"%.2f".format(ingresosHoy)}")
                if (stockBajo > 0) Text("⚠️ $stockBajo productos con stock bajo", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun AdminCard(title: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().height(100.dp), onClick = onClick) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
    }
}