package com.example.proyecto.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.proyecto.utils.Constants

@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Buscar medicamento...") },
        modifier = modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
fun MedicineCard(
    nombre: String,
    precio: Double,
    stock: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    imageUrl: String? = null
) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imageUrl != null) {
                Image(
                    painter = rememberAsyncImagePainter(Constants.BASE_URL + imageUrl),
                    contentDescription = nombre,
                    modifier = Modifier
                        .size(60.dp)
                        .padding(end = 8.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Sin imagen",
                    modifier = Modifier.size(60.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(nombre, style = MaterialTheme.typography.titleMedium)
                Text("Precio: S/ ${"%.2f".format(precio)}")
                Text("Stock: $stock", color = if (stock < 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                }
            }
        }
    }
}

@Composable
fun AddEditMedicineDialog(
    onDismiss: () -> Unit,
    onConfirm: (Map<String, Any>) -> Unit,
    initialData: Map<String, Any>? = null
) {
    var nombre by remember { mutableStateOf(initialData?.get("nombre") as? String ?: "") }
    var categoria by remember { mutableStateOf(initialData?.get("categoria") as? String ?: "") }
    var precio by remember { mutableStateOf(initialData?.get("precio")?.toString() ?: "") }
    var stock by remember { mutableStateOf(initialData?.get("stock")?.toString() ?: "") }
    var fechaVencimiento by remember { mutableStateOf(initialData?.get("fecha_vencimiento") as? String ?: "") }
    var descripcion by remember { mutableStateOf(initialData?.get("descripcion") as? String ?: "") }
    var costoAdquisicion by remember { mutableStateOf(initialData?.get("costo_adquisicion")?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialData == null) "Agregar Producto" else "Editar Producto") },
        text = {
            Column {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
                OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoría") })
                OutlinedTextField(value = precio, onValueChange = { precio = it }, label = { Text("Precio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = fechaVencimiento, onValueChange = { fechaVencimiento = it }, label = { Text("Fecha Vencimiento (YYYY-MM-DD)") })
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") })
                OutlinedTextField(value = costoAdquisicion, onValueChange = { costoAdquisicion = it }, label = { Text("Costo Adquisición") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
        },
        confirmButton = {
            Button(onClick = {
                val data: Map<String, Any> = mapOf(
                    "nombre" to nombre,
                    "categoria" to categoria,
                    "precio" to (precio.toDoubleOrNull() ?: 0.0),
                    "stock" to (stock.toIntOrNull() ?: 0),
                    "fecha_vencimiento" to fechaVencimiento,
                    "descripcion" to descripcion,
                    "costo_adquisicion" to (costoAdquisicion.toDoubleOrNull() ?: 0.0)
                )
                onConfirm(data)
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}