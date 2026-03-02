package com.sample.modulith.events

data class PaymentCompletedEvent(
    val orderId: Long,
    val paymentId: Long,
    val amount: Long,
)
