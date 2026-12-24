package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.navigation.NavController

@Composable
fun CustomerHomeScreen(
    navController: NavController
) {

    var selectedService by remember { mutableStateOf("Haircut") }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "💈 Smart Barber",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Welcome!",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Search Barber") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Select Service")

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { selectedService = "Haircut" },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Haircut")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { selectedService = "Beard Trim" },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Beard Trim")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Selected: $selectedService")
        Button(
            onClick = {
                println("Book Appointment Clicked")
                navController.navigate("booking")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Book Appointment")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                navController.navigate("my_bookings")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📅 My Bookings")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                navController.navigate("appointment_history")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📜 Appointment History")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                navController.navigate("customer_profile")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("👤 My Profile")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                navController.navigate("barber_search")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔍 Search Barbers")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                navController.navigate("favorite_barbers")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("❤️ Favorite Barbers")
        }

        Button(
            onClick = {
                navController.navigate("review")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("⭐ Rate & Review")
        }



    }
}

