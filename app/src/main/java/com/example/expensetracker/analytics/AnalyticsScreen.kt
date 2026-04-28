package com.example.expensetracker.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Calendar

@Composable
fun AnalyticsScreen() {

    val viewModel: AnalyticsViewModel = viewModel()

    // Load current month analytics
    LaunchedEffect(Unit) {
        val cal = Calendar.getInstance()
        viewModel.loadAnalytics(
            cal.get(Calendar.MONTH),
            cal.get(Calendar.YEAR)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Analytics",
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Spending by Category",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (viewModel.categoryTotals.isEmpty()) {
            Text("No expense data found")
        } else {
            viewModel.categoryTotals.forEach { (category, amount) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(category)
                        Text("₹$amount")
                    }
                }
            }
        }
    }
}
