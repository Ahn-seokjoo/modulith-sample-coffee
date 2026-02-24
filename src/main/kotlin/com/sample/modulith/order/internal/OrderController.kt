package com.sample.modulith.order.internal

import com.sample.modulith.order.OrderService
import com.sample.modulith.order.toMenuItem
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class OrderController(
    private val orderService: OrderService,
) {

    @PostMapping("/orders")
    fun order(
        @RequestBody request: OrderRequest,
    ) {
        orderService.order(menu = request.menu.map { it.toMenuItem() })
    }
}
