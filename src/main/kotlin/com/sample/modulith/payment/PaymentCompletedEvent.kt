package com.sample.modulith.payment

data class PaymentCompletedEvent(
    val orderId: Long,
    val paymentId: Long,
    val amount: Long,
)
