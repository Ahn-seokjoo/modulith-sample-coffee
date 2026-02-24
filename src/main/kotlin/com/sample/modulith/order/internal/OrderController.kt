package com.sample.modulith.order.internal

import com.sample.modulith.order.OrderResponse
import com.sample.modulith.order.OrderService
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
    ): OrderResponse {
        return orderService.order(menu = request.menu)
    }
}
