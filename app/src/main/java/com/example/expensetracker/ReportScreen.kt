package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.expensetracker.model.CategorySpend
import com.example.expensetracker.ui.components.AnimatedDonutChart
import com.example.expensetracker.ui.components.LegendItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import kotlinx.coroutines.tasks.await
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.intl.Locale
import com.example.expensetracker.utils.generateMonthlyReportPdf
import com.example.expensetracker.utils.sharePdf


@Composable
fun ReportScreen(navController: NavHostController) {

    val user = FirebaseAuth.getInstance().currentUser ?: return
    val firestore = FirebaseFirestore.getInstance()

    var categoryData by remember { mutableStateOf<List<CategorySpend>>(emptyList()) }
    var monthlyTrend by remember { mutableStateOf<List<Float>>(emptyList()) }
    var topExpenses by remember { mutableStateOf<List<Pair<String, Float>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val context = LocalContext.current
    var showMonthlySummary by remember { mutableStateOf(false) }
    val sortedCategories = categoryData.sortedByDescending { it.amount }



    val totalSpent = categoryData.sumOf { it.amount.toDouble() }.toFloat()
    val maxExpense = monthlyTrend.maxOrNull()?.takeIf { it > 0 } ?: 1f

    LaunchedEffect(Unit) {
        loading = true

        val result = firestore.collection("users")
            .document(user.uid)
            .collection("transactions")
            .whereEqualTo("type", "expense")
            .get()
            .await()

        val categoryMap = mutableMapOf<String, Float>()
        val monthMap = mutableMapOf<Int, Float>()
        val expenseList = mutableListOf<Pair<String, Float>>()

        for (doc in result) {

            val category = doc.getString("category")
                ?: doc.getString("title")
                ?: "Others"

            val amount = doc.getLong("amount")?.toFloat() ?: 0f
            val timestamp = doc.getTimestamp("timestamp")

            categoryMap[category] = (categoryMap[category] ?: 0f) + amount
            expenseList.add(category to amount)

            timestamp?.toDate()?.let {
                val cal = Calendar.getInstance()
                cal.time = it
                val month = cal.get(Calendar.MONTH)
                monthMap[month] = (monthMap[month] ?: 0f) + amount
            }
        }

        categoryData = categoryMap.map {
            CategorySpend(it.key, it.value)
        }

        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        monthlyTrend = (5 downTo 0).map {
            val m = (currentMonth - it + 12) % 12
            monthMap[m] ?: 0f
        }

        topExpenses = expenseList
            .sortedByDescending { it.second }
            .take(3)

        loading = false
    }

    Scaffold(
        containerColor = Color(0xFFF7F6FB)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            /* ---------- HEADER ---------- */
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column {
                        Text(
                            "Analytics",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Your spending insights",
                            color = Color.White.copy(0.9f)
                        )
                    }

                    IconButton(
                        onClick = { showMonthlySummary = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Monthly Summary Report",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                }
            }


            /* ---------- SUMMARY ---------- */
            AnalyticsSummary(
                total = totalSpent,
                topCategory = categoryData.maxByOrNull { it.amount }?.category ?: "—"
            )
            if (showMonthlySummary) {
                MonthlySummaryDialog(
                    totalSpent = totalSpent,
                    topCategory = categoryData.maxByOrNull { it.amount }?.category ?: "—",
                    onDownloadAndShare = {
                        val pdfFile = generateMonthlyReportPdf(
                            context = context,
                            totalSpent = totalSpent,
                            topCategory = categoryData.maxByOrNull { it.amount }?.category ?: "—",
                            aiSuggestion = "Reduce spending in high expense categories",
                            budgetSuccess = 72
                        )
                        sharePdf(context, pdfFile)
                    },
                    onDismiss = { showMonthlySummary = false }
                )
            }

            /* ---------- MONTHLY SUMMARY REPORT ---------- */


            /* ---------- CATEGORY CHART ---------- */
            AnalyticsCard("Spending by Category") {

                if (loading) {
                    CircularProgressIndicator()
                    return@AnalyticsCard
                }

                if (categoryData.isEmpty()) {
                    Text("No expense data yet", color = Color.Gray)
                    return@AnalyticsCard
                }

                val colors = listOf(
                    Color(0xFFEF5350),
                    Color(0xFF42A5F5),
                    Color(0xFFFFCA28),
                    Color(0xFF66BB6A),
                    Color(0xFFAB47BC)
                )

                // 🔥 IMPORTANT: sort ONCE and reuse everywhere

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedDonutChart(
                        values = sortedCategories.map { it.amount },
                        colors = colors,
                        centerText = "₹${totalSpent.toInt()}",
                        centerSubText = "Total Spent"
                    )
                }

                Spacer(Modifier.height(16.dp))

                val topCategory = sortedCategories.firstOrNull()?.category

                sortedCategories.forEachIndexed { index, item ->

                    val percent =
                        if (totalSpent == 0f) 0
                        else ((item.amount / totalSpent) * 100).toInt()

                    val isTop = item.category == topCategory

                    LegendItem(
                        name = if (isTop)
                            "🔥 ${item.category} ($percent%)"
                        else
                            "${item.category} ($percent%)",

                        amount = "₹${item.amount.toInt()}",
                        color = colors[index % colors.size],
                        isHighlighted = isTop
                    )
                }
            }


                /* ---------- MONTHLY TREND ---------- */
            AnalyticsCard("Monthly Trend") {

                if (monthlyTrend.isEmpty()) {
                    Text("No monthly data", color = Color.Gray)
                    return@AnalyticsCard
                }

                val monthLabels = (5 downTo 0).map {
                    Calendar.getInstance().apply {
                        add(Calendar.MONTH, -it)
                    }.getDisplayName(
                        Calendar.MONTH,
                        Calendar.SHORT,
                        java.util.Locale.getDefault()
                    ) ?: ""
                }

                val maxValue = monthlyTrend.maxOrNull()?.takeIf { it > 0 } ?: 1f

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    monthlyTrend.forEachIndexed { index, value ->

                        val barHeight =
                            ((value / maxValue) * 120)
                                .coerceAtLeast(12f)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(barHeight.dp)
                                    .background(
                                        Color(0xFF6C5CE7),
                                        RoundedCornerShape(12.dp)
                                    )
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                monthLabels[index],
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }


            /* ---------- TOP EXPENSES ---------- */
            AnalyticsCard("Top Expenses") {
                topExpenses.forEach {
                    TopExpenseItem(it.first, it.second)
                }
            }

            /* ---------- AI INSIGHT ---------- */
            AIInsightCard(
                text = "You spent most on ${
                    categoryData.maxByOrNull { it.amount }?.category ?: "expenses"
                }. Consider setting a budget next month."
            )

            Spacer(Modifier.height(90.dp))
        }
    }
}

/* ================== SMALL COMPOSABLES ================== */

@Composable
fun AnalyticsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun AnalyticsSummary(total: Float, topCategory: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF6C5CE7))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Total Spent", color = Color.White.copy(0.8f))
            Text(
                "₹${total.toInt()}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Highest spending: $topCategory",
                color = Color.White.copy(0.9f)
            )
        }
    }
}
@Composable
fun MonthlySummaryEntry(navController: NavHostController) {
    Card(
        onClick = { navController.navigate("monthly_summary") },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7FF))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {

            Text(
                text = "Monthly Summary Report",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Auto-generated monthly spending overview",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}


@Composable
fun TopExpenseItem(name: String, amount: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F7FB))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFFEDE7FF), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("₹", fontWeight = FontWeight.Bold, color = Color(0xFF6C5CE7))
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Medium)
                Text("Expense", fontSize = 12.sp, color = Color.Gray)
            }

            Text(
                "₹${amount.toInt()}",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD63031)
            )
        }
    }
}

@Composable
fun AIInsightCard(text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFC8E6C9), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("💡", fontSize = 22.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text("AI Insight", fontWeight = FontWeight.Bold)
                Text(text, color = Color(0xFF2E7D32))
            }
        }
    }
}
@Composable
fun MonthlySummaryDialog(
    totalSpent: Float,
    topCategory: String,
    onDownloadAndShare: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Monthly Summary Report",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("• Total Spent: ₹${totalSpent.toInt()}")
                Text("• Highest Category: $topCategory")
                Text("• Budget Success Rate: 72%")
                Text("• AI Suggestion:")
                Text(
                    "Reduce spending in high expense categories.",
                    color = Color(0xFF2E7D32)
                )
            }
        },
        confirmButton = {
            Button(onClick = onDownloadAndShare) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Download & Share PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

