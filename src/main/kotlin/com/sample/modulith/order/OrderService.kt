package com.sample.modulith.order

import com.sample.modulith.inventory.InventoryService
import com.sample.modulith.inventory.MenuId
import com.sample.modulith.order.event.OrderEvent
import com.sample.modulith.order.event.OrderItemType
import com.sample.modulith.order.internal.Order
import com.sample.modulith.order.internal.OrderRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrderService(
    private val inventoryService: InventoryService,
    private val orderRepository: OrderRepository,
    private val applicationEventPublisher: ApplicationEventPublisher,
) {
    @Transactional
    fun order(menu: List<MenuItem>): OrderResponse {
        if (inventoryService.canOrder(menus = menu.map { MenuId.valueOf(it.name) }).not()) {
            throw IllegalStateException("재고가 부족합니다")
        }
        val order = orderRepository.save(Order(menuItems = menu.toMutableList(), status = OrderStatus.PAYMENT_PENDING))
        applicationEventPublisher.publishEvent(
            OrderEvent(
                orderId = order.id,
                menuItem = order.menuItems.map { OrderItemType.valueOf(it.name) },
                totalPrice = order.totalPrice,
            )
        )
        return OrderResponse(orderId = order.id, status = order.status)
    }
}
