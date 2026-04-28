package com.example.expensetracker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState


@Composable
fun BottomNavBar(navController: NavHostController) {

    val items = listOf(
        "home",
        "ai",
        "budget",
        "report",
        "settings"
    )

    val icons = mapOf(
        "home" to Icons.Default.Home,
        "ai" to Icons.Default.Insights,
        "budget" to Icons.Default.AccountBalance,
        "report" to Icons.Default.PieChart,
        "settings" to Icons.Default.Settings
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { route ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo("home") {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        icons[route] ?: Icons.Default.Home,
                        contentDescription = route
                    )
                },
                label = {
                    Text(route.replaceFirstChar { it.uppercase() })
                }
            )
        }
    }
}
