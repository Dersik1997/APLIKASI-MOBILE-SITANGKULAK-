package com.example.sitangkulak.model

data class Order(
    val orderId: String,
    val buyerName: String,
    val buyerPhone: String,
    val buyerAddress: String,
    val items: String,
    val total: String,
    val method: String,
    val lat: Double,
    val lng: Double,
    val status: String
)