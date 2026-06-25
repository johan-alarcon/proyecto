package com.example.proyecto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proyecto.ui.screens.*
import com.example.proyecto.ui.viewmodel.AuthViewModel
import com.example.proyecto.ui.viewmodel.InventoryViewModel
import com.example.proyecto.utils.SessionManager

@Composable
fun NavGraph(sessionManager: SessionManager) {
    val navController = rememberNavController()
    val authViewModel = AuthViewModel()
    val inventoryViewModel = InventoryViewModel()

    NavHost(navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController) }
        composable("admin_login") { AdminLoginScreen(navController, authViewModel) }
        composable("user_login") { UserLoginScreen(navController, authViewModel) }
        composable("register") { RegisterScreen(navController, authViewModel) }
        composable("register_admin") { RegisterAdminScreen(navController, authViewModel) }
        composable("admin_panel") { AdminPanelScreen(navController, inventoryViewModel) }
        composable("add_edit_medicine/{medicineId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("medicineId")?.toIntOrNull()
            AddEditMedicineScreen(navController, inventoryViewModel, id)
        }
        composable("inventory_list") { InventoryListScreen(navController, inventoryViewModel) }
        composable("statistics") { StatisticsScreen(navController, inventoryViewModel) }
        composable("tienda") { /* Aquí irá la pantalla de tienda para clientes (Sprint 3) */ }
    }
}