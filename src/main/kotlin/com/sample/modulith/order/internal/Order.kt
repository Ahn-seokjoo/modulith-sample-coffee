package com.sample.modulith.order.internal

import com.sample.modulith.order.MenuItem
import com.sample.modulith.order.OrderStatus
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table

@Entity
@Table(name = "orders")
class Order(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Enumerated(EnumType.STRING)
    var status: OrderStatus = OrderStatus.CREATED,

    @ElementCollection
    @CollectionTable(name = "order_menu_items", joinColumns = [JoinColumn(name = "order_id")])
    @Enumerated(EnumType.STRING)
    @Column(name = "menu_item")
    val menuItems: MutableList<MenuItem> = mutableListOf(),
) {
    val totalPrice: Long
        get() = menuItems.sumOf { it.price }.toLong()

    fun markAsPaid() {
        check(status == OrderStatus.PAYMENT_PENDING) { "결제 대기 상태가 아님: $status" }
        status = OrderStatus.PAID
    }

    fun startPreparing() {
        check(status == OrderStatus.PAID) { "결제 완료 상태가 아님: $status" }
        status = OrderStatus.PREPARING
    }
}
