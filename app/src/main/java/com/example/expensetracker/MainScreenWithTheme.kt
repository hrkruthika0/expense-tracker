package com.example.expensetracker

import androidx.compose.runtime.Composable

@Composable
fun MainScreenWithTheme(
    isDarkMode: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    AppNavigation(
        isDarkMode = isDarkMode,
        onThemeChange = onThemeChange
    )
}
