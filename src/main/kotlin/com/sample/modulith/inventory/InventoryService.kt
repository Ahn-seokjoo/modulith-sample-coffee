package com.sample.modulith.inventory

interface InventoryService {
    fun canOrder(menus: List<MenuId>): Boolean
    fun deduct(menus: List<MenuId>)
}
