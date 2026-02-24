package com.sample.modulith.payment.internal

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

enum class PaymentStatus { COMPLETED, FAILED }

@Entity
@Table(name = "payments")
class Payment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    val orderId: Long,
    val amount: Long,

    @Enumerated(EnumType.STRING)
    val status: PaymentStatus = PaymentStatus.COMPLETED,
)
