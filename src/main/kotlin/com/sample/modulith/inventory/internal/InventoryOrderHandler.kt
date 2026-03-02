package com.sample.modulith.inventory.internal

import com.sample.modulith.order.event.OrderEvent
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

@Component
class InventoryOrderHandler(
    private val pendingDeductionRepository: PendingDeductionRepository,
) {
    // OrderEvent 구독 → 메뉴 정보를 pending으로 저장
    // 결제 완료 이벤트가 먼저 처리될 경우를 대비해 보관
    @ApplicationModuleListener
    fun handle(event: OrderEvent) {
        pendingDeductionRepository.save(
            PendingDeduction(orderId = event.orderId, menuItems = event.menuItem)
        )
    }
}
