package com.sample.modulith.order.event

data class OrderEvent(
    val orderId: Long,
    val menuItem: List<OrderItemType>,
    val totalPrice: Long,
)
