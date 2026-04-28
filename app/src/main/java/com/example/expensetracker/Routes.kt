package com.example.expensetracker

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object AI : Screen("ai")
    object Budget : Screen("budget")
    object Report : Screen("report")
    object Settings : Screen("settings")
    object Profile : Screen("profile")
}
