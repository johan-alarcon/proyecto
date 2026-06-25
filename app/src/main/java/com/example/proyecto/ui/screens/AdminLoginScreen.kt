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
import com.example.proyecto.utils.SessionManager

@Composable
fun AdminLoginScreen(
    navController: NavController,
    sessionManager: SessionManager,
    authViewModel: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("admin@farmacia.com") }
    var password by remember { mutableStateOf("admin123") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val loginResult by authViewModel.loginResult.observeAsState()

    LaunchedEffect(loginResult) {
        loginResult?.let { result ->
            result.fold(
                onSuccess = { user ->
                    if (user?.rol == "admin") {
                        // Guardar usuario en SessionManager
                        sessionManager.saveUser(user)
                        navController.navigate("admin_panel") {
                            popUpTo("admin_login") { inclusive = true }
                        }
                    } else {
                        errorMsg = "Acceso solo para administradores"
                    }
                },
                onFailure = { exception ->
                    errorMsg = exception.message ?: "Error de autenticación"
                }
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Inicio de Sesión - Administrador", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { authViewModel.login(email, password) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar")
        }
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Credenciales: admin@farmacia.com / admin123",
            style = MaterialTheme.typography.bodySmall
        )
    }
}