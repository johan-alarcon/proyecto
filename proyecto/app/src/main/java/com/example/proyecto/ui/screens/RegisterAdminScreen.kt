package com.example.proyecto.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.proyecto.ui.viewmodel.AuthViewModel
import com.example.proyecto.utils.Constants

@Composable
fun RegisterAdminScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val registerResult by authViewModel.registerResult.observeAsState()

    LaunchedEffect(registerResult) {
        registerResult?.let { result ->
            result.fold(
                onSuccess = {
                    navController.navigate("admin_login") {
                        popUpTo("register_admin") { inclusive = true }
                    }
                },
                onFailure = { exception ->
                    errorMsg = exception.message ?: "Error"
                }
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crear cuenta de Administrador", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña (mínimo 8 caracteres)") }, visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(value = codigo, onValueChange = { codigo = it }, label = { Text("Código secreto") })
        Spacer(modifier = Modifier.height(16.dp))
        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                when {
                    nombre.isBlank() -> errorMsg = "Nombre requerido"
                    email.isBlank() -> errorMsg = "Email requerido"
                    password.length < 8 -> errorMsg = "Mínimo 8 caracteres"
                    codigo != Constants.SECRET_CODE -> errorMsg = "Código secreto incorrecto"
                    else -> authViewModel.registerAdmin(nombre, email, password, codigo)
                }
            }
        ) { Text("Crear cuenta") }
        TextButton(onClick = { navController.popBackStack() }) { Text("Volver") }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Esta cuenta tendrá acceso total al sistema", style = MaterialTheme.typography.bodySmall)
    }
}