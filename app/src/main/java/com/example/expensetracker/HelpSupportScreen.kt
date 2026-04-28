package com.example.expensetracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(navController: NavHostController) {

    val screenBg = Color(0xFF0A6CF1)   // ✅ Your marked color

    Scaffold(
        containerColor = screenBg,     // ✅ FULL SCREEN background
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Help & Support",
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = screenBg
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Email: support@spendsense.com")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Phone: +91 9876543210")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("FAQ: www.spendsense.com/help")
                }
            }
        }
    }
}
