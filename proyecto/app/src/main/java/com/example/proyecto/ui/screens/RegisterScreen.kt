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

@Composable
fun RegisterScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val registerResult by authViewModel.registerResult.observeAsState()

    LaunchedEffect(registerResult) {
        registerResult?.let { result ->
            result.fold(
                onSuccess = {
                    navController.navigate("user_login") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onFailure = { exception ->
                    errorMsg = exception.message ?: "Error al registrarse"
                }
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre completo") })
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo electrónico") })
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirmar contraseña") }, visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono (opcional)") })
        Spacer(modifier = Modifier.height(16.dp))
        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                when {
                    nombre.isBlank() -> errorMsg = "Nombre requerido"
                    !email.contains("@") -> errorMsg = "Email inválido"
                    password.length < 6 -> errorMsg = "Mínimo 6 caracteres"
                    password != confirmPassword -> errorMsg = "Las contraseñas no coinciden"
                    else -> authViewModel.register(nombre, email, password)
                }
            }
        ) { Text("Registrarse") }
        TextButton(onClick = { navController.popBackStack() }) { Text("Volver") }
    }
}