package com.example.expensetracker.ui.components


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.model.TransactionModel

@Composable
fun TransactionItem(txn: TransactionModel) {
    val color = if (txn.type == "income") Color(0xFF4CAF50) else Color(0xFFF44336)



    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(txn.title, fontSize = 16.sp)

            Text(
                text = "₹${txn.amount}",

                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
