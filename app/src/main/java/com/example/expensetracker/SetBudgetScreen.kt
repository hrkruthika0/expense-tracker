package com.example.expensetracker

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate

@Composable
fun SetBudgetScreen(navController: NavController) {

    val db = FirebaseFirestore.getInstance()
    val uid = "b5CwfzTwarZDnhuEaVGZceoVQ22"

    var budget by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("Set Monthly Budget", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = budget,
            onValueChange = { budget = it },
            label = { Text("Enter amount") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val amount = budget.toIntOrNull() ?: return@Button

                db.collection("users")
                    .document(uid)
                    .collection("budgets")
                    .document("monthly")
                    .update("totalBudget", amount)

                navController.popBackStack()
            }
        ) {
            Text("Save Budget")
        }
    }
}
