package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.navigation.NavController

@Composable
fun BarberHomeScreen(
    navController: NavController
) {

    var openAppointments by remember { mutableStateOf(false) }
    var openProfile by remember { mutableStateOf(false) }
    var openNotifications by remember {mutableStateOf(false)}
    val totalAppointments = 5
    val completedAppointments = 2
    val pendingAppointments = totalAppointments - completedAppointments

    if (openAppointments) {
        BarberAppointmentsScreen()
        return
    }
    if(openProfile){
        BarberProfileScreen(
            navController = navController,
            barberId = "royal_mens_salon"
        )
        return
    }
    if (openNotifications) {
        BarberNotificationsScreen()
        return
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "💈 Barber Dashboard",
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome Barber!",
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("📅 Today's Appointments: $totalAppointments")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("✅ Completed: $completedAppointments")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("⏳ Pending: $pendingAppointments")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    openAppointments = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("📋 View Appointments")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    openNotifications = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🔔 Notifications")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    navController.navigate("barber_reviews")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("⭐ Reviews")
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    openProfile = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("👤 My Profile")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    // We'll add this later
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🚪 Logout")
            }
        }
    }
}

