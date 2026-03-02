package com.sample.modulith.inventory.internal

import com.sample.modulith.inventory.MenuId
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version

@Entity
@Table(name = "inventories")
class Inventory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0L,

    @Enumerated(EnumType.STRING)
    val menuId: MenuId,

    // 하루 수량 10개라는 예시를 잡아본다
    var quantity: Int = 10,

    @Version
    val version: Int = 0,
)
