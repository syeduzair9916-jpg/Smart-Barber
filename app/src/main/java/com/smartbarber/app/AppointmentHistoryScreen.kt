package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
data class AppointmentHistory(
    val barber: String,
    val service: String,
    val date: String,
    val time: String,
    val status: String
)

@Composable
fun AppointmentHistoryScreen() {

    var openReview by remember { mutableStateOf(false) }

    if (openReview) {
        ReviewScreen()
        return
    }

    val appointments = listOf(
        AppointmentHistory(
            "Mohammed Ali",
            "Haircut",
            "15 July 2026",
            "10:00 AM",
            "Completed"
        ),
        AppointmentHistory(
            "Mohammed Ali",
            "Beard Trim",
            "17 July 2026",
            "2:30 PM",
            "Completed"
        ),
        AppointmentHistory(
            "Mohammed Ali",
            "Hair Spa",
            "20 July 2026",
            "4:00 PM",
            "Cancelled"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        items(appointments) { appointment ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = appointment.service,
                        fontSize = 22.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Barber: ${appointment.barber}")
                    Text("Date: ${appointment.date}")
                    Text("Time: ${appointment.time}")
                    Text("Status: ${appointment.status}")
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (appointment.status == "Completed")
                            "💇 Visit Completed"
                        else
                            "❌ Appointment Cancelled"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (appointment.status == "Completed") {

                        Button(
                            onClick = {
                                openReview = true
                            }
                        ) {
                            Text("Leave Review")
                        }

                    }

                }

            }

        }

    }

}

