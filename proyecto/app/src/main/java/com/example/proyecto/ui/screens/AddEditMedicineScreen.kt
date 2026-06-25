package com.example.proyecto.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.proyecto.data.model.Medicine
import com.example.proyecto.ui.viewmodel.InventoryViewModel

@Composable
fun AddEditMedicineScreen(
    navController: NavController,
    inventoryViewModel: InventoryViewModel = viewModel(),
    medicineId: Int? = null
) {
    val medicines by inventoryViewModel.medicines.observeAsState(emptyList())
    val existingMedicine = if (medicineId != null && medicineId > 0) medicines.find { it.id == medicineId } else null

    var nombre by remember { mutableStateOf(existingMedicine?.nombre ?: "") }
    var categoria by remember { mutableStateOf(existingMedicine?.categoria ?: "") }
    var precio by remember { mutableStateOf(existingMedicine?.precio?.toString() ?: "") }
    var stock by remember { mutableStateOf(existingMedicine?.stock?.toString() ?: "") }
    var fechaVencimiento by remember { mutableStateOf(existingMedicine?.fecha_vencimiento ?: "") }
    var descripcion by remember { mutableStateOf(existingMedicine?.descripcion ?: "") }
    var costoAdquisicion by remember { mutableStateOf(existingMedicine?.costo_adquisicion?.toString() ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val operationResult by inventoryViewModel.operationResult.observeAsState()

    LaunchedEffect(operationResult) {
        operationResult?.let { result ->
            result.fold(
                onSuccess = {
                    navController.popBackStack()
                },
                onFailure = { exception ->
                    errorMsg = exception.message
                }
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(if (existingMedicine == null) "Agregar Producto" else "Editar Producto", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
        OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoría") })
        OutlinedTextField(value = precio, onValueChange = { precio = it }, label = { Text("Precio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(value = fechaVencimiento, onValueChange = { fechaVencimiento = it }, label = { Text("Fecha Vencimiento (YYYY-MM-DD)") })
        OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") })
        OutlinedTextField(value = costoAdquisicion, onValueChange = { costoAdquisicion = it }, label = { Text("Costo Adquisición") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                val precioDouble = precio.toDoubleOrNull()
                val stockInt = stock.toIntOrNull()
                if (nombre.isBlank() || categoria.isBlank() || precioDouble == null || stockInt == null || fechaVencimiento.isBlank()) {
                    errorMsg = "Complete todos los campos obligatorios"
                    return@Button
                }
                val medicine = Medicine(
                    id = existingMedicine?.id ?: 0,
                    nombre = nombre,
                    categoria = categoria,
                    precio = precioDouble,
                    stock = stockInt,
                    fecha_vencimiento = fechaVencimiento,
                    descripcion = descripcion,
                    costo_adquisicion = costoAdquisicion.toDoubleOrNull()
                )
                if (existingMedicine == null) inventoryViewModel.addMedicine(medicine)
                else inventoryViewModel.updateMedicine(medicine)
            }
        ) {
            Text(if (existingMedicine == null) "Agregar" else "Actualizar")
        }
        TextButton(onClick = { navController.popBackStack() }) { Text("Cancelar") }
    }
}