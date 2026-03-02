package com.sample.modulith.inventory.internal

import com.sample.modulith.inventory.MenuId
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class InventoryInitializer(
    private val inventoryRepository: InventoryRepository,
) : ApplicationRunner {
    override fun run(args: ApplicationArguments) {
        if (inventoryRepository.count() > 0) return

        MenuId.entries.forEach { menuId ->
            inventoryRepository.save(Inventory(menuId = menuId, quantity = 10))
        }
    }
}
