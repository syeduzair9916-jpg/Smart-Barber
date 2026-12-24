package com.smartbarber.app

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReviewScreen() {

    var rating by remember { mutableStateOf(5) }
    var reviewText by remember { mutableStateOf("") }

    val firestore = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "⭐ Rate Your Experience",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Select Rating")

        Row {

            for (i in 1..5) {

                Button(
                    onClick = { rating = i },
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text("$i⭐")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = reviewText,
            onValueChange = { reviewText = it },
            label = { Text("Write your review") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                val user = FirebaseAuthManager.auth.currentUser

                if (user == null) {
                    Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val today = SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                ).format(Date())

                val review = Review(
                    customerName = user.displayName ?: "Customer",
                    customerEmail = user.email ?: "",
                    barberName = "Smart Barber",
                    rating = rating,
                    review = reviewText,
                    date = today
                )

                firestore.collection("reviews")
                    .add(review)
                    .addOnSuccessListener {
                        Toast.makeText(
                            context,
                            "Review Submitted!",
                            Toast.LENGTH_SHORT
                        ).show()

                        reviewText = ""
                        rating = 5
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            context,
                            it.message,
                            Toast.LENGTH_LONG
                        ).show()
                    }

            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit Review")
        }
    }
}