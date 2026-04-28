package com.example.expensetracker

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.model.CategoryBudget
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun BudgetScreen() {

    val context = LocalContext.current
    val user = FirebaseAuth.getInstance().currentUser ?: return
    val firestore = FirebaseFirestore.getInstance()

    var showDialog by remember { mutableStateOf(false) }
    var inputBudget by remember { mutableStateOf("") }

    var monthlyBudget by remember { mutableStateOf(0L) }
    var categoryBudgets by remember {
        mutableStateOf<Map<String, CategoryBudget>>(emptyMap())
    }

    /* ---------------- LOAD DATA ---------------- */

    LaunchedEffect(Unit) {
        firestore.collection("users")
            .document(user.uid)
            .collection("budgets")
            .document("monthly")
            .addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    monthlyBudget = doc.getLong("totalBudget") ?: 0L
                }
            }
    }

    LaunchedEffect(Unit) {
        firestore.collection("users")
            .document(user.uid)
            .collection("categoryBudgets")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    categoryBudgets = snapshot.documents.associate { doc ->
                        doc.id to (doc.toObject(CategoryBudget::class.java)
                            ?: CategoryBudget())
                    }
                }
            }
    }

    /* ---------------- CALCULATIONS ---------------- */

    val totalSpent = categoryBudgets.values.sumOf { it.spent }
    val remaining = (monthlyBudget - totalSpent).coerceAtLeast(0)
    val progress =
        if (monthlyBudget > 0) totalSpent.toFloat() / monthlyBudget else 0f
    val usedPercent = (progress * 100).toInt()
    val savings = (monthlyBudget - totalSpent).coerceAtLeast(0)

    /* ---------------- UI ---------------- */

    Scaffold { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F3FA))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = paddingValues.calculateBottomPadding() + 24.dp)


        ) {

            /* ---------- HEADER ---------- */

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF6A51A3)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Budget Manager", color = Color.White, fontSize = 22.sp)
                    Text(
                        "Track your monthly spending limits",
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            /* ---------- MONTHLY BUDGET ---------- */

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Monthly Budget", fontSize = 18.sp)
                    Text("₹$totalSpent / ₹$monthlyBudget", fontSize = 16.sp)
                }

                Button(
                    onClick = { showDialog = true },
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Set Budget")
                }
            }

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = progress.coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = Color(0xFF6A51A3),
                trackColor = Color(0xFFE0D7F3)
            )

            Spacer(Modifier.height(8.dp))

            Text("$usedPercent% used", color = Color.Red)
            Text("₹$remaining remaining")

            Spacer(Modifier.height(32.dp))

            /* ---------- CATEGORY BUDGETS ---------- */

            Text("Category Budgets", fontSize = 20.sp)
            Spacer(Modifier.height(16.dp))

            if (categoryBudgets.isEmpty()) {
                Text("No category budgets found", color = Color.Gray)
            }

            categoryBudgets.forEach { (category, data) ->

                val catProgress =
                    if (data.limit > 0) data.spent.toFloat() / data.limit else 0f

                Column(modifier = Modifier.padding(bottom = 20.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(category, fontSize = 16.sp)
                        Text("${(catProgress * 100).toInt()}%")
                    }

                    LinearProgressIndicator(
                        progress = catProgress.coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = Color(0xFF6A51A3),
                        trackColor = Color(0xFFE0D7F3)
                    )

                    Text(
                        "₹${data.spent} / ₹${data.limit}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            /* ---------- SAVINGS CARD ---------- */

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF5E5A6F)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Savings This Month",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "₹$savings",
                        color = Color.White,
                        fontSize = 22.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    /* ---------------- SET BUDGET DIALOG ---------------- */

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Set Monthly Budget") },
            text = {
                OutlinedTextField(
                    value = inputBudget,
                    onValueChange = { inputBudget = it },
                    label = { Text("Enter amount") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    val value = inputBudget.toLongOrNull()
                    if (value == null) {
                        Toast.makeText(
                            context,
                            "Enter valid amount",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    firestore.collection("users")
                        .document(user.uid)
                        .collection("budgets")
                        .document("monthly")
                        .set(mapOf("totalBudget" to value))
                        .addOnSuccessListener {
                            inputBudget = ""
                            showDialog = false
                            Toast.makeText(
                                context,
                                "Budget saved",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
