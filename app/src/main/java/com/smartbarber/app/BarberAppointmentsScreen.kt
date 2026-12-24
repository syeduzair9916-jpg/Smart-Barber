package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

@Composable
fun BarberAppointmentsScreen() {
    val firestore = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val ownerUid = FirebaseAuthManager.auth.currentUser?.uid

    var bookings by remember { mutableStateOf(listOf<Booking>()) }
    var searchText by remember { mutableStateOf("") }

    DisposableEffect(ownerUid) {
        val barberListener = mutableListOf<ListenerRegistration>()
        val bookingListeners = mutableListOf<ListenerRegistration>()
        val bookingsByBarber = mutableMapOf<String, List<Booking>>()

        if (ownerUid == null) {
            bookings = emptyList()
        } else {
            val listener = firestore.collection("barbers")
                .whereEqualTo("ownerUid", ownerUid)
                .addSnapshotListener { barberSnapshot, barberError ->
                    if (barberError != null) {
                        android.widget.Toast.makeText(
                            context,
                            "Failed to load barber profiles: ${barberError.message}",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    } else {
                        // Remove listeners from the previous barber list.
                        bookingListeners.forEach { it.remove() }
                        bookingListeners.clear()
                        bookingsByBarber.clear()

                        val barberIds = barberSnapshot?.documents?.map { it.id }
                            ?: emptyList()

                        if (barberIds.isEmpty()) {
                            bookings = emptyList()
                        } else {
                            barberIds.forEach { barberId ->
                                bookingsByBarber[barberId] = emptyList()

                                val bookingListener =
                                    firestore.collection("bookings")
                                        .whereEqualTo("barberId", barberId)
                                        .addSnapshotListener { bookingSnapshot, bookingError ->
                                            if (bookingError != null) {
                                                android.widget.Toast.makeText(
                                                    context,
                                                    "Failed to load appointments: ${bookingError.message}",
                                                    android.widget.Toast.LENGTH_LONG
                                                ).show()
                                            } else {
                                                bookingsByBarber[barberId] =
                                                    bookingSnapshot?.documents
                                                        ?.mapNotNull { document ->
                                                            document.toObject(
                                                                Booking::class.java
                                                            )?.apply {
                                                                documentId = document.id
                                                            }
                                                        }
                                                        ?: emptyList()

                                                bookings =
                                                    bookingsByBarber.values.flatten()
                                            }
                                        }

                                bookingListeners.add(bookingListener)
                            }
                        }
                    }
                }

            barberListener.add(listener)
        }

        onDispose {
            barberListener.forEach { it.remove() }
            bookingListeners.forEach { it.remove() }
        }
    }

    val sortedBookings = bookings.sortedBy {
        when (it.status) {
            "Pending" -> 0
            "Accepted" -> 1
            "Rejected" -> 2
            "Cancelled" -> 3
            else -> 4
        }
    }

    val filteredBookings = sortedBookings.filter {
        it.customerName.contains(searchText, ignoreCase = true) ||
                it.customerEmail.contains(searchText, ignoreCase = true)
    }

    val totalBookings = bookings.size
    val pendingCount = bookings.count { it.status == "Pending" }
    val acceptedCount = bookings.count { it.status == "Accepted" }
    val rejectedCount = bookings.count { it.status == "Rejected" }
    val cancelledCount = bookings.count { it.status == "Cancelled" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF5F5F5)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📊 Today's Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("📅 Total Appointments: $totalBookings")
                Text("🟡 Pending: $pendingCount")
                Text("🟢 Accepted: $acceptedCount")
                Text("🔴 Rejected: $rejectedCount")
                Text("⚫ Cancelled: $cancelledCount")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search Customer") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredBookings) { booking ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Text(
                                    text = booking.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = booking.customerEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.ContentCut,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(booking.service)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(booking.date)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(booking.time)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        StatusChip(booking.status)

                        if (booking.status == "Pending") {
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        firestore.collection("bookings")
                                            .document(booking.documentId)
                                            .update("status", "Accepted")
                                            .addOnFailureListener { error ->
                                                android.widget.Toast.makeText(
                                                    context,
                                                    "Could not accept booking: ${error.message}",
                                                    android.widget.Toast.LENGTH_LONG
                                                ).show()
                                            }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CAF50)
                                    )
                                ) {
                                    Text("Accept")
                                }

                                Button(
                                    onClick = {
                                        val safeDate =
                                            booking.date.replace("/", "-")
                                        val safeTime = booking.time
                                            .replace(":", "-")
                                            .replace(" ", "")

                                        val slotId =
                                            "${booking.barberId}_${safeDate}_$safeTime"

                                        val bookingRef =
                                            firestore.collection("bookings")
                                                .document(booking.documentId)

                                        val slotRef =
                                            firestore.collection("bookedSlots")
                                                .document(slotId)

                                        firestore.runTransaction { transaction ->
                                            val slotSnapshot =
                                                transaction.get(slotRef)

                                            transaction.update(
                                                bookingRef,
                                                "status",
                                                "Rejected"
                                            )

                                            if (slotSnapshot.exists()) {
                                                transaction.delete(slotRef)
                                            }
                                        }.addOnFailureListener { error ->
                                            android.widget.Toast.makeText(
                                                context,
                                                "Could not reject booking: ${error.message}",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFF44336)
                                    )
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val (color, textColor) = when (status) {
        "Pending" -> Color(0xFFFFC107) to Color.Black
        "Accepted" -> Color(0xFF4CAF50) to Color.White
        "Rejected" -> Color(0xFFF44336) to Color.White
        "Cancelled" -> Color.DarkGray to Color.White
        else -> Color.Gray to Color.White
    }

    Surface(
        color = color,
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}