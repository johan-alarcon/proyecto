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
import com.example.proyecto.ui.components.MedicineCard
import com.example.proyecto.ui.viewmodel.InventoryViewModel

@Composable
fun InventoryListScreen(
    navController: NavController,
    inventoryViewModel: InventoryViewModel = viewModel()
) {
    val medicines by inventoryViewModel.medicines.observeAsState(emptyList())
    val operationResult by inventoryViewModel.operationResult.observeAsState()

    LaunchedEffect(Unit) {
        inventoryViewModel.loadMedicines()
    }

    LaunchedEffect(operationResult) {
        operationResult?.let { result ->
            if (result.isSuccess) {
                inventoryViewModel.loadMedicines()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Editar Productos (${medicines.size} total)", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn {
            items(medicines) { medicine ->
                MedicineCard(
                    nombre = medicine.nombre,
                    precio = medicine.precio,
                    stock = medicine.stock,
                    onEdit = { navController.navigate("add_edit_medicine/${medicine.id}") },
                    onDelete = { inventoryViewModel.deleteMedicine(medicine.id) },
                    imageUrl = medicine.imagen
                )
            }
        }
    }
}