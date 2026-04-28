package com.example.expensetracker

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.foundation.shape.RoundedCornerShape
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore


@Composable
fun IncomeRangeScreen(navController: NavHostController) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = FirebaseFirestore.getInstance()

    var min by remember { mutableStateOf(40000f) }
    var max by remember { mutableStateOf(50000f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Monthly Income Range", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        Text("Min: ₹${min.toInt()}")
        Slider(
            value = min,
            onValueChange = { min = it },
            valueRange = 0f..100000f
        )

        Text("Max: ₹${max.toInt()}")
        Slider(
            value = max,
            onValueChange = { max = it },
            valueRange = 0f..200000f
        )

        Spacer(Modifier.height(20.dp))

        Button(onClick = {
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "settings.incomeMin" to min.toInt(),
                        "settings.incomeMax" to max.toInt()
                    )
                )
                .addOnSuccessListener {
                    navController.popBackStack()
                }
        }) {
            Text("Save")
        }
    }
}
