package com.sample.modulith.order.internal

import com.sample.modulith.payment.event.PaymentCompletedEvent
import org.springframework.data.repository.findByIdOrNull
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

@Component
class OrderPaymentHandler(
    private val orderRepository: OrderRepository,
) {

    @ApplicationModuleListener
    fun handle(event: PaymentCompletedEvent) {
        val order = orderRepository.findByIdOrNull(event.orderId)
            ?: throw IllegalArgumentException("${event.orderId} 주문은 없음")
        order.markAsPaid()
        orderRepository.save(order)
    }
}
