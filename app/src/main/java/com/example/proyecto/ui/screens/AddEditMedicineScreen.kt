package com.example.proyecto.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.proyecto.data.model.Medicine
import com.example.proyecto.ui.viewmodel.InventoryViewModel
import com.example.proyecto.utils.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicineScreen(
    navController: NavController,
    inventoryViewModel: InventoryViewModel = viewModel(),
    medicineId: Int? = null
) {
    val context = LocalContext.current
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

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
    }

    DisposableEffect(Unit) {
        onDispose {
            inventoryViewModel.clearOperationResult()
        }
    }

    LaunchedEffect(operationResult) {
        operationResult?.let { result ->
            result.onSuccess {
                inventoryViewModel.clearOperationResult()
                navController.popBackStack()
            }
            result.onFailure { exception ->
                errorMsg = exception.message
                inventoryViewModel.clearOperationResult()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existingMedicine == null) "Agregar Producto" else "Editar Producto") },
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it },
                label = { Text("Categoría") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = stock,
                onValueChange = { stock = it },
                label = { Text("Stock") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fechaVencimiento,
                onValueChange = { fechaVencimiento = it },
                label = { Text("Fecha Vencimiento (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = costoAdquisicion,
                onValueChange = { costoAdquisicion = it },
                label = { Text("Costo Adquisición") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // --- Sección de imagen ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Seleccionar imagen")
                }

                val imageUrl = when {
                    selectedImageUri != null -> selectedImageUri.toString()
                    existingMedicine?.imagen != null -> Constants.BASE_URL + existingMedicine.imagen
                    else -> null
                }

                if (imageUrl != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUrl),
                        contentDescription = "Vista previa",
                        modifier = Modifier
                            .size(80.dp)
                            .padding(4.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Sin imagen",
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
            }

            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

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
                        costo_adquisicion = costoAdquisicion.toDoubleOrNull(),
                        imagen = existingMedicine?.imagen
                    )

                    if (existingMedicine == null) {
                        inventoryViewModel.addMedicineWithImage(medicine, selectedImageUri, context)
                    } else {
                        inventoryViewModel.updateMedicineWithImage(medicine, selectedImageUri, context)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (existingMedicine == null) "Guardar Producto" else "Actualizar Producto")
            }
        }
    }
}