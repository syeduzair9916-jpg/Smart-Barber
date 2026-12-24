package com.smartbarber.app

data class Review(
    var documentId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val barberName: String = "",
    val rating: Int = 5,
    val review: String = "",
    val date: String = ""
)