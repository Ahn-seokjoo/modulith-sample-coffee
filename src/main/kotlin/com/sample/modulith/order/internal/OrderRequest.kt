package com.sample.modulith.order.internal

import com.sample.modulith.order.MenuItem

data class OrderRequest(
    val menu: List<MenuItem> = emptyList(),
)
