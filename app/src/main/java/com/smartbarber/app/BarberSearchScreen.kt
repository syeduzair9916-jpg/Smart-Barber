package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

data class SearchBarber(
    val id: String,
    val name: String,
    val rating: String
)

@Composable
fun BarberSearchScreen(
    navController: NavController
) {
    var search by remember { mutableStateOf("") }
    var barbers by remember { mutableStateOf(emptyList<SearchBarber>()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf("") }

    val firestore = remember { FirebaseFirestore.getInstance() }

    LaunchedEffect(Unit) {
        firestore.collection("barbers")
            .get()
            .addOnSuccessListener { snapshot ->
                barbers = snapshot.documents.map { document ->
                    SearchBarber(
                        id = document.id,
                        name = document.getString("shopName")
                            ?: document.getString("barberName")
                            ?: "Unnamed barber",
                        rating = document.get("rating")?.toString()
                            ?: "Not rated"
                    )
                }
                isLoading = false
            }
            .addOnFailureListener { error ->
                loadError = error.message ?: "Could not load barbers"
                isLoading = false
            }
    }

    val filteredBarbers = barbers.filter {
        it.name.contains(search, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Search Barber") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            loadError.isNotEmpty() -> {
                Text("Could not load barbers: $loadError")
            }

            filteredBarbers.isEmpty() -> {
                Text("No barbers found in Firestore.")
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = filteredBarbers,
                        key = { barber -> barber.id }
                    ) { barber ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = barber.name,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "⭐ ${barber.rating}",
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        navController.navigate(
                                            "barber_profile/${barber.id}"
                                        )
                                    }
                                ) {
                                    Text("View Profile")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}