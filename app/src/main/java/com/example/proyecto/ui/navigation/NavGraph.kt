package com.example.proyecto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyecto.ui.screens.*
import com.example.proyecto.ui.viewmodel.AuthViewModel
import com.example.proyecto.ui.viewmodel.CartViewModel
import com.example.proyecto.ui.viewmodel.InventoryViewModel
import com.example.proyecto.utils.SessionManager

@Composable
fun NavGraph(sessionManager: SessionManager) {
    val navController = rememberNavController()
    val authViewModel = AuthViewModel()
    val inventoryViewModel = InventoryViewModel()
    // Una única instancia de CartViewModel compartida
    val cartViewModel: CartViewModel = viewModel()

    NavHost(navController, startDestination = "welcome") {
        composable("welcome") {
            WelcomeScreen(navController)
        }
        composable("user_login") {
            UserLoginScreen(navController, sessionManager, authViewModel)
        }
        composable("admin_login") {
            AdminLoginScreen(navController, sessionManager, authViewModel)
        }
        composable("register") {
            RegisterScreen(navController, authViewModel)
        }
        composable("register_admin") {
            RegisterAdminScreen(navController, authViewModel)
        }
        composable("admin_panel") {
            AdminPanelScreen(navController, sessionManager, inventoryViewModel)
        }
        composable(
            route = "add_edit_medicine/{medicineId}",
            arguments = listOf(navArgument("medicineId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medicineId = backStackEntry.arguments?.getString("medicineId")?.toIntOrNull()
            AddEditMedicineScreen(navController, inventoryViewModel, medicineId)
        }
        composable("inventory_list") {
            InventoryListScreen(navController, inventoryViewModel)
        }
        composable("statistics") {
            StatisticsScreen(navController, inventoryViewModel)
        }
        composable("tienda") {
            TiendaScreen(navController, sessionManager, cartViewModel)
        }
        composable("cart") {
            CartScreen(navController, cartViewModel)
        }
        composable("payment") {
            PaymentScreen(navController, sessionManager, cartViewModel)
        }
        composable("confirmation/{codigo}/{total}") { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo") ?: ""
            val total = backStackEntry.arguments?.getString("total")?.toDoubleOrNull() ?: 0.0
            OrderConfirmationScreen(navController, codigo, total)
        }
        composable("order_history") {
            OrderHistoryScreen(navController)
        }
        composable("order_detail/{orderId}") { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")?.toIntOrNull() ?: 0
            OrderDetailScreen(navController, orderId)
        }
        // Rutas para administrador de pedidos
        composable("admin_orders") {
            AdminOrdersScreen(navController)
        }
        composable("admin_order_detail/{orderId}") { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")?.toIntOrNull() ?: 0
            OrderDetailAdminScreen(navController, orderId)
        }
    }
}