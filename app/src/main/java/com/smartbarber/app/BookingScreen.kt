package com.smartbarber.app

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(barberId: String) {
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }

    var services by remember { mutableStateOf(listOf<Pair<String, Int>>()) }
    var selectedService by remember { mutableStateOf("") }
    var selectedPrice by remember { mutableStateOf(0) }

    var barberName by remember { mutableStateOf("Loading...") }
    var shopName by remember { mutableStateOf("Loading...") }
    var openingTime by remember { mutableStateOf("9:00 AM") }
    var closingTime by remember { mutableStateOf("9:00 PM") }

    var availableTimeSlots by remember { mutableStateOf(listOf<String>()) }
    var serviceMenuExpanded by remember { mutableStateOf(false) }
    var bookingConfirmed by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()

    // Load barber details and services.
    LaunchedEffect(barberId) {
        firestore.collection("barbers")
            .document(barberId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    barberName = document.getString("barberName") ?: "Unknown Barber"
                    shopName = document.getString("shopName") ?: "Unknown Shop"
                    openingTime = document.getString("openingTime") ?: "9:00 AM"
                    closingTime = document.getString("closingTime") ?: "9:00 PM"

                    val serviceList = (document.getString("services") ?: "")
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }

                    val priceList = (document.getString("prices") ?: "")
                        .split(",")
                        .mapNotNull { item ->
                            val parts = item.trim().split(" ")
                            if (parts.size < 2) {
                                null
                            } else {
                                val name = parts.dropLast(1).joinToString(" ")
                                val price = parts.last().toIntOrNull()
                                if (price == null) null else name to price
                            }
                        }

                    services = serviceList.map { serviceName ->
                        val price = priceList.firstOrNull {
                            it.first.equals(serviceName, ignoreCase = true)
                        }?.second ?: 0

                        serviceName to price
                    }
                } else {
                    Toast.makeText(context, "Barber not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    context,
                    "Failed to load barber: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Generate working-hour slots and remove slots already reserved.
    LaunchedEffect(selectedDate, barberId, openingTime, closingTime) {
        if (selectedDate.isBlank()) {
            availableTimeSlots = emptyList()
            selectedTime = ""
            return@LaunchedEffect
        }

        selectedTime = ""

        val allSlots = mutableListOf<String>()

        try {
            val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
            val opening = timeFormat.parse(openingTime)
            val closing = timeFormat.parse(closingTime)

            if (opening == null || closing == null) {
                Toast.makeText(
                    context,
                    "Invalid barber working hours",
                    Toast.LENGTH_SHORT
                ).show()
                availableTimeSlots = emptyList()
                return@LaunchedEffect
            }

            val calendar = Calendar.getInstance().apply { time = opening }
            val closingCalendar = Calendar.getInstance().apply { time = closing }

            while (calendar.before(closingCalendar)) {
                allSlots.add(timeFormat.format(calendar.time))
                calendar.add(Calendar.MINUTE, 30)
            }
        } catch (error: Exception) {
            Toast.makeText(
                context,
                "Invalid barber working hours",
                Toast.LENGTH_SHORT
            ).show()
            availableTimeSlots = emptyList()
            return@LaunchedEffect
        }

        firestore.collection("bookedSlots")
            .whereEqualTo("barberId", barberId)
            .whereEqualTo("date", selectedDate)
            .get()
            .addOnSuccessListener { snapshot ->
                val bookedTimes = snapshot.documents
                    .filter { document ->
                        val status = document.getString("status")
                        status == "Pending" || status == "Accepted"
                    }
                    .mapNotNull { document ->
                        document.getString("time")
                    }

                availableTimeSlots = allSlots.filter { slot ->
                    bookedTimes.none { booked ->
                        booked.equals(slot, ignoreCase = true)
                    }
                }
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    context,
                    "Failed to load time slots: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    if (bookingConfirmed) {
        BookingConfirmationScreen(
            barberName = barberName,
            shopName = shopName,
            service = selectedService,
            date = selectedDate,
            time = selectedTime
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📅 Book Appointment",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(shopName, style = MaterialTheme.typography.titleLarge)
        Text(barberName, style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(20.dp))

        ExposedDropdownMenuBox(
            expanded = serviceMenuExpanded,
            onExpandedChange = { serviceMenuExpanded = !serviceMenuExpanded }
        ) {
            OutlinedTextField(
                value = selectedService,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Service") },
                placeholder = { Text("Choose a service") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = serviceMenuExpanded
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = serviceMenuExpanded,
                onDismissRequest = { serviceMenuExpanded = false }
            ) {
                services.forEach { service ->
                    DropdownMenuItem(
                        text = { Text("${service.first} - ₹${service.second}") },
                        onClick = {
                            selectedService = service.first
                            selectedPrice = service.second
                            serviceMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedService.isNotEmpty()) {
            Text(
                text = "Price: ₹$selectedPrice",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = selectedDate,
            onValueChange = { selectedDate = it },
            label = { Text("Enter Date (DD/MM/YYYY)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (selectedDate.isNotBlank()) {
            Text(
                text = "Available Time Slots",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (availableTimeSlots.isEmpty()) {
                Text(
                    text = "No available slots",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                availableTimeSlots.chunked(2).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            Button(
                                onClick = { selectedTime = slot },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedTime == slot) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            ) {
                                Text(slot)
                            }
                        }

                        if (rowSlots.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        if (selectedTime.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Selected Time: $selectedTime",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (selectedService.isBlank()) {
                    Toast.makeText(context, "Please select a service", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (selectedDate.isBlank()) {
                    Toast.makeText(context, "Please enter a date", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (selectedTime.isBlank()) {
                    Toast.makeText(context, "Please select a time slot", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val user = FirebaseAuthManager.auth.currentUser
                if (user == null) {
                    Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val booking = Booking(
                    customerId = user.uid,
                    customerName = user.displayName ?: "Customer",
                    customerEmail = user.email ?: "",
                    barberId = barberId,
                    barberName = barberName,
                    shopName = shopName,
                    service = selectedService,
                    price = selectedPrice,
                    date = selectedDate,
                    time = selectedTime,
                    status = "Pending"
                )

                val bookingRef = firestore.collection("bookings").document()
                val safeDate = selectedDate.replace("/", "-")
                val safeTime = selectedTime
                    .replace(":", "-")
                    .replace(" ", "")
                val slotRef = firestore.collection("bookedSlots")
                    .document("${barberId}_${safeDate}_$safeTime")

                firestore.runTransaction { transaction ->
                    if (transaction.get(slotRef).exists()) {
                        throw IllegalStateException(
                            "That time slot was just booked. Please choose another."
                        )
                    }

                    transaction.set(bookingRef, booking)
                    transaction.set(
                        slotRef,
                        mapOf(
                            "barberId" to barberId,
                            "date" to selectedDate,
                            "time" to selectedTime,
                            "bookingId" to bookingRef.id,
                            "status" to "Pending"
                        )
                    )
                }.addOnSuccessListener {
                    Toast.makeText(context, "Booking Saved!", Toast.LENGTH_SHORT).show()
                    bookingConfirmed = true
                }.addOnFailureListener { error ->
                    Toast.makeText(
                        context,
                        "Failed to save booking: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirm Booking")
        }
    }
}