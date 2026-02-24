package com.sample.modulith.order

import com.sample.modulith.order.event.OrderEvent
import com.sample.modulith.order.internal.Order
import com.sample.modulith.order.internal.OrderRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val applicationEventPublisher: ApplicationEventPublisher,
) {
    fun order(menu: List<MenuItem>) {
        // 주문
        val order = orderRepository.save(Order(menuItems = menu.toMutableList()))
        // 이벤트 발행
        applicationEventPublisher.publishEvent(
            OrderEvent(
                orderId = order.id.toString(),
                totalPrice = order.totalPrice,
            )
        )
    }
}
