package com.sample.modulith.inventory.internal

import com.sample.modulith.inventory.InventoryService
import com.sample.modulith.inventory.MenuId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class InventoryServiceImpl(
    private val inventoryRepository: InventoryRepository,
) : InventoryService {

    @Transactional(readOnly = true)
    override fun canOrder(menus: List<MenuId>): Boolean {
        val required = menus.groupingBy { it }.eachCount()
        val inventories = inventoryRepository
            .findAllByMenuIdIn(required.keys.toList())
            .associateBy { it.menuId }

        return required.all { (menuId, quantity) ->
            (inventories[menuId]?.quantity ?: 0) >= quantity
        }
    }

    @Transactional
    override fun deduct(menus: List<MenuId>) {
        val required = menus.groupingBy { it }.eachCount()
        required.forEach { (menuId, qty) ->
            val affected = inventoryRepository.deductQuantity(menuId, qty)
            if (affected == 0) throw IllegalStateException("재고 부족: $menuId")
        }
    }
}
