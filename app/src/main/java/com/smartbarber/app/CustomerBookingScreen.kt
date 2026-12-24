package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CustomerBookingScreen() {

    var selectedBarber by remember { mutableStateOf("Ali") }
    var selectedDate by remember { mutableStateOf("20 July") }
    var selectedTime by remember { mutableStateOf("10:00 AM") }
    var bookingDone by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Book Appointment",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = selectedBarber,
            onValueChange = { selectedBarber = it },
            label = { Text("Barber Name") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = selectedDate,
            onValueChange = { selectedDate = it },
            label = { Text("Appointment Date") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = selectedTime,
            onValueChange = { selectedTime = it },
            label = { Text("Time Slot") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            bookingDone = true
        }) {
            Text("Book Now")
        }

        if (bookingDone) {
            Spacer(modifier = Modifier.height(20.dp))

            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("✅ Booking Successful")
                    Text("Barber: $selectedBarber")
                    Text("Date: $selectedDate")
                    Text("Time: $selectedTime")
                }
            }
        }
    }
}

