package com.fred.motocontrolapp.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.fred.motocontrolapp.ui.screen.*
import com.fred.motocontrolapp.ui.viewmodel.MainViewModel

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Determinar la pantalla inicial basándose en si el usuario ya está logueado
    val startRoute = if (viewModel.isUserLoggedIn()) "home" else "login"

    // Mostrar BottomBar solo si no estamos en la pantalla de Login
    val showBottomBar = currentDestination?.route != "login"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color(0xFF1B2D36),
                    tonalElevation = 8.dp
                ) {
                    // HOME
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentDestination?.hierarchy?.any { it.route == "home" } == true,
                        onClick = {
                            navController.navigate("home") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White,
                            unselectedTextColor = Color.White,
                            indicatorColor = Color(0xFF2C5364)
                        )
                    )
                    // CARRERA
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.DirectionsBike, contentDescription = "Carrera") },
                        label = { Text("Carrera") },
                        selected = currentDestination?.hierarchy?.any { it.route == "add_carrera" } == true,
                        onClick = {
                            navController.navigate("add_carrera") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White,
                            unselectedTextColor = Color.White,
                            indicatorColor = Color(0xFF2C5364)
                        )
                    )
                    // GASTO
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.AttachMoney, contentDescription = "Gasto") },
                        label = { Text("Gasto") },
                        selected = currentDestination?.hierarchy?.any { it.route == "add_gasto" } == true,
                        onClick = {
                            navController.navigate("add_gasto") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White,
                            unselectedTextColor = Color.White,
                            indicatorColor = Color(0xFF2C5364)
                        )
                    )
                    // HISTORIAL
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Historial") },
                        label = { Text("Historial") },
                        selected = currentDestination?.hierarchy?.any { it.route == "historial" } == true,
                        onClick = {
                            navController.navigate("historial") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White,
                            unselectedTextColor = Color.White,
                            indicatorColor = Color(0xFF2C5364)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.padding(if (showBottomBar) innerPadding else PaddingValues(0.dp))
        ) {
            composable("login") {
                LoginScreen(navController = navController, viewModel = viewModel)
            }
            composable("home") {
                HomeScreen(navController = navController, viewModel = viewModel)
            }
            composable("add_carrera") {
                AddCarreraScreen(navController = navController, viewModel = viewModel)
            }
            composable("add_gasto") {
                AddGastoScreen(navController = navController, viewModel = viewModel)
            }
            composable("historial") {
                HistorialScreen(navController = navController, viewModel = viewModel)
            }
        }
    }
}
