package com.example.expensetracker.analytics

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class AnalyticsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var categoryTotals by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    fun loadAnalytics(month: Int, year: Int) {
        val userId = auth.currentUser?.uid ?: return

        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1, 0, 0, 0)
        val start = calendar.time

        calendar.add(Calendar.MONTH, 1)
        val end = calendar.time

        db.collection("users")
            .document(userId)
            .collection("transactions")
            .whereEqualTo("type", "expense")
            .whereGreaterThanOrEqualTo("timestamp", start)
            .whereLessThan("timestamp", end)
            .get()
            .addOnSuccessListener { snapshot ->
                val map = mutableMapOf<String, Int>()

                snapshot.documents.forEach { doc ->
                    val category = doc.getString("category") ?: "Others"
                    val amount = doc.getLong("amount")?.toInt() ?: 0
                    map[category] = map.getOrDefault(category, 0) + amount
                }

                categoryTotals = map
            }
    }
}
