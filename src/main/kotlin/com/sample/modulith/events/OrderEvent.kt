package com.sample.modulith.events

data class OrderEvent(
    val orderId: Long,
    val menuItem: List<OrderItemType>,
    val totalPrice: Long,
)
