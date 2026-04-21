package com.shinki.store.ui

import com.shinki.store.R
import com.shinki.store.data.Product
import java.text.NumberFormat
import java.util.Locale

fun Product.placeholderDrawableRes(): Int = when (imageStyle) {
    1 -> R.drawable.product_tile_1
    2 -> R.drawable.product_tile_2
    else -> R.drawable.product_tile_3
}

fun formatPriceRub(price: Int): String {
    return when {
        price >= 1000 -> "${price / 1000} ${(price % 1000).toString().padStart(3, '0')} ₽"
        else -> "$price ₽"
    }
}

fun Product.productImageRes(): Int {
    return when (id) {
        1L -> R.drawable.oil      // Масло
        2L -> R.drawable.tire    // Шина
        3L -> R.drawable.valve     // Клапана
        4L -> R.drawable.napkin      // Салфетка
        5L -> R.drawable.scraper      // Скребок
        6L -> R.drawable.aromatizer      // Ароматизатор
        7L -> R.drawable.engine     // Двигатель
        8L -> R.drawable.gear     // Шестерни
        9L -> R.drawable.cylinder_head     // ГБЦ
        else -> placeholderDrawableRes()
    }
}
