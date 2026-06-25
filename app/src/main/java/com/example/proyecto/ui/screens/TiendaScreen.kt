package com.example.proyecto.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.proyecto.MainActivity
import com.example.proyecto.data.model.Medicine
import com.example.proyecto.ui.components.SearchBar
import com.example.proyecto.ui.viewmodel.CartViewModel
import com.example.proyecto.ui.viewmodel.CatalogViewModel
import com.example.proyecto.utils.SessionManager
import com.example.proyecto.utils.Constants
import com.example.proyecto.ui.theme.PrimaryTeal
import java.util.Locale

private val OrangeBar = Color(0xFFFF9800)
private val OrangeLight = Color(0xFFFFE0B2)
private val TealButton = PrimaryTeal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiendaScreen(
    navController: NavController,
    sessionManager: SessionManager,
    cartViewModel: CartViewModel = viewModel(),
    catalogViewModel: CatalogViewModel = viewModel()
) {
    val context = LocalContext.current
    val medicines by catalogViewModel.filteredMedicines.observeAsState(emptyList())
    val isLoading by catalogViewModel.isLoading.observeAsState(false)
    val itemCount by cartViewModel.itemCount.observeAsState(0)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todo") }

    val categories = listOf("Todo", "Analgésicos", "Vitaminas", "Antibióticos", "Cuidado")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Catálogo",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrangeBar
                ),
                actions = {
                    // ✅ BOTÓN DE HISTORIAL DE PEDIDOS
                    IconButton(onClick = { navController.navigate("order_history") }) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "Historial de pedidos",
                            tint = Color.White
                        )
                    }

                    BadgedBox(badge = {
                        if (itemCount > 0) {
                            Badge(
                                containerColor = Color.White,
                                contentColor = OrangeBar
                            ) {
                                Text("$itemCount")
                            }
                        }
                    }) {
                        IconButton(onClick = { navController.navigate("cart") }) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Carrito",
                                tint = Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            cartViewModel.clearCart()
                            sessionManager.clear()
                            val intent = Intent(context, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            context.startActivity(intent)
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Cerrar sesión",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            SearchBar(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    catalogViewModel.search(it)
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        onClick = {
                            selectedCategory = category
                            catalogViewModel.filterByCategory(category)
                        },
                        label = {
                            Text(
                                category,
                                color = if (isSelected) OrangeBar else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        selected = isSelected,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = if (isSelected) OrangeLight else MaterialTheme.colorScheme.surfaceVariant,
                            selectedContainerColor = OrangeLight
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OrangeBar)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(medicines) { medicine ->
                        ProductCardCliente(
                            medicine = medicine,
                            onAddToCart = { cartViewModel.addToCart(medicine) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCardCliente(medicine: Medicine, onAddToCart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mostrar imagen (si existe) o placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (medicine.imagen != null && medicine.imagen.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(Constants.BASE_URL + medicine.imagen),
                        contentDescription = medicine.nombre,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Sin imagen",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                medicine.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Categoría: ${medicine.categoria}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                String.format(Locale.getDefault(), "S/ %.2f", medicine.precio),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                "Stock: ${medicine.stock}",
                style = MaterialTheme.typography.bodySmall,
                color = if (medicine.stock < 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Button(
                onClick = onAddToCart,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TealButton,
                    contentColor = Color.White
                )
            ) {
                Text("Agregar al carrito", fontWeight = FontWeight.Medium)
            }
        }
    }
}