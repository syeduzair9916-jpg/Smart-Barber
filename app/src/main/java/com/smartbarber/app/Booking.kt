package com.smartbarber.app

data class Booking(
    var documentId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val barberId: String = "",
    val barberName: String = "",
    val shopName: String = "",
    val service: String = "",
    val price: Int = 0,
    val date: String = "",
    val time: String = "",
    val status: String = "Pending"
)