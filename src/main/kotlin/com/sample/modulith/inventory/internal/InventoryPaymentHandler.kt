package com.sample.modulith.inventory.internal

import com.sample.modulith.inventory.InventoryService
import com.sample.modulith.inventory.MenuId
import com.sample.modulith.payment.event.PaymentCompletedEvent
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

@Component
class InventoryPaymentHandler(
    private val pendingDeductionRepository: PendingDeductionRepository,
    private val inventoryService: InventoryService,
) {
    // PaymentCompletedEvent 구독 → pending 조회 → 재고 차감 → pending 삭제
    // pending 없으면 예외 → event_publications FAILED → resubmitter 재시도
    @ApplicationModuleListener
    fun handle(event: PaymentCompletedEvent) {
        val pending = pendingDeductionRepository.findById(event.orderId)
            .orElseThrow { IllegalStateException("pending 없음, 재시도 대기: orderId=${event.orderId}") }

        inventoryService.deduct(pending.menuItems.map { MenuId.valueOf(it.name) })
        pendingDeductionRepository.delete(pending)
    }
}
