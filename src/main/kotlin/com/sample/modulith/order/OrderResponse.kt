package com.sample.modulith.order

data class OrderResponse(
    val orderId: Long,
    val status: OrderStatus,
)
