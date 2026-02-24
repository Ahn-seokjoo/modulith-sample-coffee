package com.sample.modulith.order

import com.sample.modulith.order.event.OrderEvent
import com.sample.modulith.order.internal.Order
import com.sample.modulith.order.internal.OrderRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val applicationEventPublisher: ApplicationEventPublisher,
) {
    @Transactional
    fun order(menu: List<MenuItem>): OrderResponse {
        val order = orderRepository.save(Order(menuItems = menu.toMutableList()))
        applicationEventPublisher.publishEvent(
            OrderEvent(
                orderId = order.id,
                totalPrice = order.totalPrice,
            )
        )
        return OrderResponse(orderId = order.id, status = order.status)
    }
}
