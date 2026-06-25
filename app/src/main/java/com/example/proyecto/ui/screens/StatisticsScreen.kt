package com.example.proyecto.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.proyecto.ui.viewmodel.InventoryViewModel
import java.time.LocalDate

@Composable
fun StatisticsScreen(
    navController: NavController,
    inventoryViewModel: InventoryViewModel = viewModel()
) {
    val medicines by inventoryViewModel.medicines.observeAsState(emptyList())
    val totalProductos = medicines.size
    val stockTotal = medicines.sumOf { it.stock }
    val valorInventario = medicines.sumOf { it.stock * it.precio }
    val currentDate = LocalDate.now().toString()
    val productosVencidos = medicines.count { it.fecha_vencimiento < currentDate }

    val masVendidos = medicines.sortedByDescending { it.stock }.take(5)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Estadísticas", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Indicadores del día", style = MaterialTheme.typography.titleLarge)
                Text("Ingresos totales (estimado): S/ ${"%.2f".format(valorInventario)}")
                Text("Número de ventas (simulado): 0")
                Text("Total de productos: $totalProductos")
                Text("Stock total: $stockTotal unidades")
                if (productosVencidos > 0) Text("⚠️ Productos vencidos: $productosVencidos", color = MaterialTheme.colorScheme.error)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Productos más vendidos", style = MaterialTheme.typography.titleLarge)
        LazyColumn {
            items(masVendidos) { product ->
                Text("${product.nombre} - Stock actual: ${product.stock}")
                Divider()
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = { navController.popBackStack() }) { Text("Volver") }
    }
}