package com.example.proyecto.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController


@Composable
fun WelcomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Tu Mejor Opción", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { navController.navigate("admin_login") }) {
            Text("Entrar como Administrador")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { navController.navigate("user_login") }) {
            Text("Entrar como Usuario")
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = { navController.navigate("register") }) {
            Text("Crear cuenta nueva")
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text("Términos de servicio", style = MaterialTheme.typography.bodySmall)
    }
}