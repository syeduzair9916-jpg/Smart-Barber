package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun BarberReviewsScreen() {

    val firestore = FirebaseFirestore.getInstance()
    var reviews by remember { mutableStateOf(listOf<Review>()) }

    val averageRating =
        if (reviews.isNotEmpty()) reviews.map { it.rating }.average()
        else 0.0

    val totalReviews = reviews.size

    LaunchedEffect(Unit) {
        firestore.collection("reviews")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    reviews = snapshot.documents.mapNotNull { document ->
                        document.toObject(Review::class.java)?.apply {
                            documentId = document.id
                        }
                    }
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Average Rating Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "⭐ Average Rating",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = String.format("%.1f ⭐", averageRating),
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = "$totalReviews Reviews",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Reviews List
        items(reviews) { review ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = if (
                            review.customerName.isNotBlank() &&
                            review.customerName != "Customer"
                        ) {
                            review.customerName
                        } else {
                            review.customerEmail
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("⭐ Rating: ${review.rating}/5")

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (review.review.isBlank())
                            "No review given"
                        else
                            review.review
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = review.date,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}