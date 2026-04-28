package com.example.expensetracker

import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun FirebasePieChart() {

    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val firestore = FirebaseFirestore.getInstance()

    var pieData by remember {
        mutableStateOf<List<PieChartData>>(emptyList())
    }

    DisposableEffect(Unit) {

        val listener = firestore
            .collection("users")
            .document(uid)
            .collection("transactions")
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) return@addSnapshotListener

                val transactions = snapshot.documents
                    .mapNotNull { it.toObject(Transaction::class.java) }

                pieData = transactions
                    .groupBy { it.title } // ✅ USE TITLE (works for income & expense)
                    .map { entry ->
                        PieChartData(
                            label = entry.key,
                            value = entry.value.sumOf { it.amount }.toFloat(),
                            color = fixedCategoryColor(entry.key)
                        )
                    }
            }

        onDispose {
            listener.remove()
        }
    }

    if (pieData.isNotEmpty()) {
        PieChartOnly(pieData)
    }
}
