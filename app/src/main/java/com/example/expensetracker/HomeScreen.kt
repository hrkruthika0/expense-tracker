package com.example.expensetracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
fun HomeScreen(navController: NavHostController) {

    val user = FirebaseAuth.getInstance().currentUser ?: return
    val db = FirebaseFirestore.getInstance()

    var transactions by remember { mutableStateOf<List<TransactionModel>>(emptyList()) }

    /* -------- LOAD TRANSACTIONS -------- */
    DisposableEffect(Unit) {
        val listener = db.collection("users")
            .document(user.uid)
            .collection("transactions")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    transactions = snapshot.documents.mapNotNull { doc ->

                        val amount = doc.getLong("amount") ?: return@mapNotNull null
                        val type = doc.getString("type") ?: return@mapNotNull null
                        val title = doc.getString("title") ?: ""

                        val timestamp = doc.getTimestamp("timestamp")
                            ?.toDate()
                            ?.time
                            ?: System.currentTimeMillis()

                        TransactionModel(
                            amount = amount,
                            title = title,
                            type = type,
                            timestamp = timestamp
                        )
                    }
                }
            }

        onDispose { listener.remove() }
    }

    /* -------- CALCULATIONS -------- */
    val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
    val expense = transactions.filter { it.type == "expense" }.sumOf { it.amount }
    val balance = income - expense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text("Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Welcome 👋", fontWeight = FontWeight.Bold)
                Text(user.email ?: "")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF6A57A5))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Total Balance", color = Color.White)
                Text(
                    "₹$balance",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard("Income", income, Color(0xFF2E7D32), Modifier.weight(1f))
            SummaryCard("Expense", expense, Color(0xFFC62828), Modifier.weight(1f))
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Recent Transactions", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))

                val recent = transactions
                    .sortedByDescending { it.timestamp }
                    .take(20)

                if (recent.isEmpty()) {
                    Text("No transactions yet", color = Color.Gray)
                } else {
                    recent.forEach {
                        TransactionRow(it)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                FirebaseAuth.getInstance().signOut()
                navController.navigate("login") {
                    popUpTo("home") { inclusive = true }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Logout",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* -------- SMALL COMPOSABLES -------- */

@Composable
fun SummaryCard(title: String, amount: Long, color: Color, modifier: Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                "₹$amount",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun TransactionRow(txn: TransactionModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(txn.title, fontWeight = FontWeight.Medium)
            Text(txn.type, fontSize = 12.sp, color = Color.Gray)
        }

        Text(
            if (txn.type == "expense") "-₹${txn.amount}" else "+₹${txn.amount}",
            fontWeight = FontWeight.Bold,
            color = if (txn.type == "expense") Color.Red else Color(0xFF2E7D32)
        )
    }
}
