package com.sample.modulith.payment.event

data class PaymentCompletedEvent(
    val orderId: Long,
    val paymentId: Long,
    val amount: Long,
)
