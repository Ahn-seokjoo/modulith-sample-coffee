package com.sample.modulith.payment.internal

import com.sample.modulith.order.event.OrderEvent
import com.sample.modulith.payment.PaymentCompletedEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

@Component
class PaymentEventHandler(
    private val paymentRepository: PaymentRepository,
    private val applicationEventPublisher: ApplicationEventPublisher,
) {
    // OrderEvent 구독 → 결제 처리 → PaymentCompletedEvent 발행
    // @ApplicationModuleListener = AFTER_COMMIT + REQUIRES_NEW TX
    @ApplicationModuleListener
    fun handle(event: OrderEvent) {
        throw RuntimeException("강제 테스트")
        val payment = paymentRepository.save(
            Payment(orderId = event.orderId, amount = event.totalPrice)
        )
        applicationEventPublisher.publishEvent(
            PaymentCompletedEvent(
                orderId = event.orderId,
                paymentId = payment.id,
                amount = payment.amount,
            )
        )
    }
}
