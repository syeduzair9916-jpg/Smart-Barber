package com.smartbarber.app

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun BarberProfileScreen(
    navController: NavController,
    barberId: String
) {

    var shopName by remember { mutableStateOf("Loading...") }
    var barberName by remember { mutableStateOf("Loading...") }
    var phone by remember { mutableStateOf("Loading...") }
    var address by remember { mutableStateOf("Loading...") }
    var openingTime by remember { mutableStateOf("Loading...") }
    var closingTime by remember { mutableStateOf("Loading...") }
    var services by remember { mutableStateOf("Loading...") }
    var prices by remember { mutableStateOf("Loading...") }

    var isFavorite by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    val firestore = remember {
        FirebaseFirestore.getInstance()
    }

    // 🔥 Load barber details from Firestore
    LaunchedEffect(barberId) {

        firestore
            .collection("barbers")
            .document(barberId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    shopName = document.get("shopName")?.toString() ?: "No shop name"

                    barberName = document.get("barberName")?.toString() ?: "No barber name"

                    phone = document.get("phone")?.toString() ?: "No phone number"

                    address = document.get("address")?.toString() ?: "No address"

                    openingTime = document.get("openingTime")?.toString() ?: "Not available"

                    closingTime = document.get("closingTime")?.toString() ?: "Not available"

                    services = document.get("services")?.toString() ?: "No services available"

                    prices = document.get("prices")?.toString() ?: "No prices available"
                }

                else {

                    Toast.makeText(
                        context,
                        "Barber not found",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    context,
                    "Failed to load barber: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        // ❤️ Check favorite status
        val currentUser = auth.currentUser

        if (currentUser != null) {

            firestore
                .collection("users")
                .document(currentUser.uid)
                .collection("favorites")
                .document(barberId)
                .get()
                .addOnSuccessListener { document ->

                    isFavorite = document.exists()
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {

        // Title + Favorite
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Barber Profile",
                style = MaterialTheme.typography.headlineMedium
            )

            IconButton(
                onClick = {

                    val currentUser = auth.currentUser

                    if (currentUser == null) {

                        Toast.makeText(
                            context,
                            "Please login first",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@IconButton
                    }

                    val favoriteRef = firestore
                        .collection("users")
                        .document(currentUser.uid)
                        .collection("favorites")
                        .document(barberId)

                    if (isFavorite) {

                        favoriteRef
                            .delete()
                            .addOnSuccessListener {

                                isFavorite = false

                                Toast.makeText(
                                    context,
                                    "Removed from favorites",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                    } else {

                        val favoriteBarber = hashMapOf(
                            "barberId" to barberId,
                            "shopName" to shopName,
                            "barberName" to barberName,
                            "phone" to phone,
                            "address" to address,
                            "openingTime" to openingTime,
                            "closingTime" to closingTime,
                            "services" to services,
                            "prices" to prices
                        )

                        favoriteRef
                            .set(favoriteBarber)
                            .addOnSuccessListener {

                                isFavorite = true

                                Toast.makeText(
                                    context,
                                    "Added to favorites ❤️",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                }
            ) {

                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Filled.FavoriteBorder
                    },
                    contentDescription = if (isFavorite) {
                        "Remove from favorites"
                    } else {
                        "Add to favorites"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = shopName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Shop Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = barberName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Barber Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = {},
            readOnly = true,
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = address,
            onValueChange = {},
            readOnly = true,
            label = { Text("Shop Address") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = openingTime,
            onValueChange = {},
            readOnly = true,
            label = { Text("Opening Time") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = closingTime,
            onValueChange = {},
            readOnly = true,
            label = { Text("Closing Time") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = services,
            onValueChange = {},
            readOnly = true,
            label = { Text("Services") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = prices,
            onValueChange = {},
            readOnly = true,
            label = { Text("Price List") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                navController.navigate("booking/$barberId")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Book Appointment")
        }
    }
}