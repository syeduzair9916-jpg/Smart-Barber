package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BarberNotificationsScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "🔔 Notifications",
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("📅 New appointment booked")
                Spacer(modifier = Modifier.height(12.dp))

                Text("✅ Appointment accepted")
                Spacer(modifier = Modifier.height(12.dp))

                Text("❌ Appointment cancelled")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "More notifications will appear here.",
            fontSize = 16.sp
        )
    }
}

