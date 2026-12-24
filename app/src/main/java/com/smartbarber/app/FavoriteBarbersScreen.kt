package com.smartbarber.app

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun FavoriteBarbersScreen(
    navController: NavController
) {

    val context = LocalContext.current

    var favorites by remember {
        mutableStateOf<List<Map<String, Any>>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    val firestore = remember {
        FirebaseFirestore.getInstance()
    }

    // 🔥 Load favorite barbers from Firebase
    LaunchedEffect(Unit) {

        val currentUser = auth.currentUser

        if (currentUser == null) {
            isLoading = false
            return@LaunchedEffect
        }

        firestore
            .collection("users")
            .document(currentUser.uid)
            .collection("favorites")
            .get()
            .addOnSuccessListener { result ->

                favorites = result.documents.map { document ->
                    document.data ?: emptyMap()
                }

                isLoading = false
            }
            .addOnFailureListener {

                isLoading = false

                Toast.makeText(
                    context,
                    "Failed to load favorites",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "❤️ Favorite Barbers",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {

            CircularProgressIndicator()

        } else if (favorites.isEmpty()) {

            Text(
                text = "No favorite barbers yet.",
                style = MaterialTheme.typography.bodyLarge
            )

        } else {

            LazyColumn {

                items(favorites) { barber ->

                    val shopName =
                        barber["shopName"]?.toString() ?: "Unknown Shop"

                    val barberName =
                        barber["barberName"]?.toString() ?: "Unknown Barber"

                    val address =
                        barber["address"]?.toString() ?: ""

                    val rating =
                        barber["rating"]?.toString() ?: ""

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        onClick = {

                            val barberId = barber["barberId"]?.toString()

                            if (!barberId.isNullOrEmpty()) {

                                navController.navigate(
                                    "barber_profile/$barberId"
                                )
                            }
                        }
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = shopName,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )

                            Text(
                                text = barberName,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text = address,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (rating.isNotEmpty()) {

                                Spacer(
                                    modifier = Modifier.height(4.dp)
                                )

                                Text(
                                    text = "⭐ $rating"
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Button(
                                onClick = {

                                    val barberId =
                                        barber["barberId"]?.toString()

                                    if (barberId != null) {

                                        firestore
                                            .collection("users")
                                            .document(auth.currentUser!!.uid)
                                            .collection("favorites")
                                            .document(barberId)
                                            .delete()
                                            .addOnSuccessListener {

                                                favorites =
                                                    favorites.filter {
                                                        it["barberId"]?.toString() != barberId
                                                    }

                                                Toast.makeText(
                                                    context,
                                                    "Removed from favorites",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("❌ Remove from Favorites")
                            }
                        }
                    }
                }
            }
        }
    }
}