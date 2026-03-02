package com.sample.modulith.inventory.internal

import com.sample.modulith.inventory.MenuId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface InventoryRepository : JpaRepository<Inventory, Long> {
    fun findAllByMenuIdIn(menuIds: List<MenuId>): List<Inventory>

    @Modifying
    @Query("UPDATE Inventory i SET i.quantity = i.quantity - :qty WHERE i.menuId = :menuId AND i.quantity >= :qty")
    fun deductQuantity(menuId: MenuId, qty: Int): Int
}
