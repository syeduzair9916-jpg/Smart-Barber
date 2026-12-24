package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BookingConfirmationScreen(
    barberName: String,
    shopName: String,
    service: String,
    date: String,
    time: String
) {

    var openMyBookings by remember { mutableStateOf(false) }

    if (openMyBookings) {
        MyBookingsScreen()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "✅ Appointment Confirmed!",
            fontSize = 26.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Barber: $barberName")
        Text("Shop: $shopName")
        Text("Service: $service")
        Text("Time: $time")
        Text("Date: $date")

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {
                openMyBookings = true
            }
        ) {
            Text("Done")
        }
    }
}