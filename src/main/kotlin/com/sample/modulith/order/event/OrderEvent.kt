package com.sample.modulith.order.event

data class OrderEvent(
    val orderId: String,
    val totalPrice: Long,
)
