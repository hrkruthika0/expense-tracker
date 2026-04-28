package com.example.expensetracker

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.expensetracker.analytics.AnalyticsScreen
import com.example.expensetracker.ai.AIChatScreen
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material3.Text
@Composable
fun AppNavigation(
    isDarkMode: Boolean,
    onThemeChange: (Boolean) -> Unit
) {

    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()




    NavHost(
        navController = navController,
        startDestination ="login"
    ) {

        // 🔐 LOGIN
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSignupClick = {
                    navController.navigate("signup")
                },
                onForgotPassword = { email ->
                    FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                }
            )
        }

        // 🆕 SIGNUP
        composable("signup") {
            SignupScreen(
                onSignupSuccess = {
                    navController.navigate("home") {
                        popUpTo("signup") { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // 🏠 HOME
        composable("home") {
            MainScaffold(navController) {
                HomeScreen(navController)
            }
        }
        composable("add_transaction") {
            AddTransactionScreen(navController)
        }


        // 💰 BUDGET
        composable("budget") {
            MainScaffold(navController) {
                BudgetScreen()
            }
        }

        // 🤖 AI INSIGHTS
        composable("ai") {
            AIInsightsScreen(navController)
        }





        // 📊 REPORT
        composable("report") {
            MainScaffold(navController) {
                ReportScreen(navController)
            }
        }

        // 📈 ANALYTICS
        composable("analytics") {
            AnalyticsScreen()
        }

        // ⚙ SETTINGS
        composable("settings") {
            MainScaffold(navController) {
                SettingsScreen(
                    navController = navController,
                    isDarkMode = isDarkMode,
                    onThemeChange = onThemeChange
                )
            }
        }

        // 👤 PROFILE
        composable("profile") {
            ProfileScreen(navController)
        }

        // 🔑 CHANGE PASSWORD
        composable("change_password") {
            ChangePasswordScreen(navController)
        }

        // 🗂 CATEGORIES
        composable("categories") {
            CategoriesScreen(navController)
        }

        // 💵 INCOME RANGE
        composable("income") {
            IncomeRangeScreen(navController)
        }

        // 💬 AI CHAT
        composable("ai_chat") {
            AIChatScreen(navController)
        }
        composable("notifications") {
            NotificationsScreen(navController)
        }
        composable("currency") {
            CurrencyScreen(navController)
        }
        composable("monthly_summary") {
            MonthlySummaryScreen(navController)
        }



    }
}