package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun MyBookingsScreen() {

    val firestore = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuthManager.auth.currentUser

    var bookings by remember {
        mutableStateOf(listOf<Booking>())
    }

    LaunchedEffect(Unit) {

        if (currentUser != null) {

            firestore.collection("bookings")
                .whereEqualTo("customerId", currentUser.uid)
                .addSnapshotListener { snapshot, error ->

                    if (snapshot != null) {

                        bookings = snapshot.documents.mapNotNull { document ->

                            document.toObject(Booking::class.java)?.apply {
                                documentId = document.id
                            }

                        }

                    }

                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "📅 My Bookings",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn {

            items(bookings) { booking ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text("Barber: ${booking.barberName}")
                        Text("Service: ${booking.service}")
                        Text("Date: ${booking.date}")
                        Text("Time: ${booking.time}")
                        Text("Status: ${booking.status}")
                        Spacer(modifier = Modifier.height(12.dp))

                        if (booking.status == "Pending") {

                            Button(
                                onClick = {

                                    firestore.collection("bookings")
                                        .document(booking.documentId)
                                        .update("status", "Cancelled")
                                        .addOnSuccessListener {

                                            bookings = bookings.map {

                                                if (it.documentId == booking.documentId)
                                                    it.copy(status = "Cancelled")
                                                else
                                                    it
                                            }

                                        }

                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel Booking")
                            }
                        }

                    }
                }
            }
        }
    }
}