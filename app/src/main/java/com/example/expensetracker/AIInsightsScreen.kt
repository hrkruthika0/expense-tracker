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
import com.example.expensetracker.model.TransactionModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AIInsightsScreen(navController: NavHostController) {

    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("User not logged in")
        }
        return
    }

    val uid = user.uid
    val db = FirebaseFirestore.getInstance()

    var transactions by remember { mutableStateOf<List<TransactionModel>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val listener = db.collection("users")
            .document(uid)
            .collection("transactions")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    transactions = snapshot.documents.mapNotNull {
                        TransactionModel(
                            amount = it.getLong("amount") ?: return@mapNotNull null,
                            title = it.getString("title") ?: "",
                            type = it.getString("type") ?: "",
                            timestamp = System.currentTimeMillis()
                        )
                    }
                }
                loading = false
            }
        onDispose { listener.remove() }
    }

    if (loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        InsightsContent(transactions, navController)
    }
}

@Composable
fun InsightsContent(
    transactions: List<TransactionModel>,
    navController: NavHostController
) {
    val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
    val expense = transactions.filter { it.type == "expense" }.sumOf { it.amount }

    val score = calculateHealthScore(income, expense)
    val weekly = expense / 4
    val topCategory = "Clothes"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6FA))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        InfoCard(
            title = "📊 Financial Health Score",
            headerColor = Color(0xFF6A57A5)
        ) {
            Text("Score: $score / 100", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Status: ${healthStatus(score)}",
                color = Color(0xFF6A57A5),
                fontSize = 16.sp
            )
        }

        InfoCard(
            title = "🤖 AI Predictions",
            headerColor = Color(0xFF6A57A5)
        ) {
            Text("Predicted Weekly Spending: ₹$weekly")
            Text("Last Month Expense: ₹$expense")
            Text("Highest Category: $topCategory (₹10000)")
        }

        InfoCard(
            title = "💡 Smart Recommendations",
            headerColor = Color(0xFF6A57A5)
        ) {
            Text(recommendationText(score))
        }

        InfoCard(
            title = "⚠️ Alerts",
            headerColor = Color(0xFF6A57A5)
        ) {
            Text("✔ You are spending normally.", color = Color(0xFF4CAF50))
        }

        Button(
            onClick = { navController.navigate("ai_chat") },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6A57A5)
            )
        ) {
            Text("💬 Chat with AI Assistant", color = Color.White, fontSize = 16.sp)
        }
    }
}

/* ---------------- HELPERS ---------------- */

fun calculateHealthScore(income: Long, expense: Long): Int {
    if (income == 0L) return 30
    val ratio = expense.toFloat() / income
    return when {
        ratio < 0.4 -> 85
        ratio < 0.6 -> 70
        ratio < 0.8 -> 55
        else -> 35
    }
}

fun healthStatus(score: Int) = when {
    score >= 80 -> "Excellent"
    score >= 60 -> "Good"
    score >= 40 -> "Average"
    else -> "Poor"
}

fun recommendationText(score: Int) = when {
    score < 50 -> "Reduce expenses immediately."
    score < 70 -> "Try cutting unnecessary expenses by 10%."
    else -> "Great financial discipline! Keep it up."
}

/* ---------------- CARD UI ---------------- */

@Composable
fun InfoCard(
    title: String,
    headerColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
                    .padding(14.dp)
            ) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content
            )
        }
    }
}
