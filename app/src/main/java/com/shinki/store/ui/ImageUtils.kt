package com.shinki.store.ui

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.shinki.store.R
import com.shinki.store.data.Product

object ImageUtils {

    fun getPlaceholderDrawable(context: Context, imageStyle: Int): Drawable? {
        return when (imageStyle) {
            1 -> ContextCompat.getDrawable(context, R.drawable.product_tile_1)
            2 -> ContextCompat.getDrawable(context, R.drawable.product_tile_2)
            3 -> ContextCompat.getDrawable(context, R.drawable.product_tile_3)
            else -> ContextCompat.getDrawable(context, R.drawable.product_tile_1)
        }
    }

    fun getProductImageResource(productId: Long): Int {
        return when (productId) {
            1L -> R.drawable.oil      // Масло
            2L -> R.drawable.gear     // Шина
            3L -> R.drawable.valve     // Клапана
            4L -> R.drawable.napkin      // Салфетка
            5L -> R.drawable.scraper      // Скребок
            6L -> R.drawable.aromatizer      // Ароматизатор
            7L -> R.drawable.engine     // Двигатель
            8L -> R.drawable.tire     // Шестерни
            9L -> R.drawable.cylinder_head     // ГБЦ
            else -> R.drawable.product_tile_1  // По умолчанию
        }
    }
}