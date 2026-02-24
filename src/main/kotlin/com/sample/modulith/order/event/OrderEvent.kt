package com.sample.modulith.order.event

data class OrderEvent(
    val orderId: Long,
    val totalPrice: Long,
)
