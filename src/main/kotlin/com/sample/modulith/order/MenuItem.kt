package com.sample.modulith.order

import java.util.Locale

enum class MenuItem(val price: Int) {
    AMERICANO(1000),
    LATTE(1500),
    NAGA(0)
}

fun String.toMenuItem(): MenuItem {
    return when {
        (equals(MenuItem.AMERICANO.toString(), ignoreCase = true)) -> MenuItem.AMERICANO
        (equals(MenuItem.LATTE.toString(), ignoreCase = true)) -> MenuItem.LATTE
        else -> MenuItem.NAGA
    }
}
