package com.sample.modulith.inventory.internal

import com.sample.modulith.order.event.OrderItemType
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn

@Entity
class PendingDeduction(
    @Id
    val orderId: Long,

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "pending_deductions", joinColumns = [JoinColumn(name = "order_id")])
    @Column(name = "menu_item")
    val menuItems: List<OrderItemType>,
)
