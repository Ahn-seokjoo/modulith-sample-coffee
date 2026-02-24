package com.sample.modulith.order.internal

import com.sample.modulith.order.MenuItem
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
    @ElementCollection
    @CollectionTable(name = "order_menu_items", joinColumns = [JoinColumn(name = "order_id")])
    @Enumerated(EnumType.STRING)
    @Column("menu_item")
    val menuItems: MutableList<MenuItem> = mutableListOf(),
) {
    val totalPrice: Long
        get() = menuItems.sumOf { menuItem -> menuItem.price }.toLong()
}
