package com.shinki.store.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: Long,
    val name: String,
    /** Цена в рублях (целое число) */
    val priceRub: Int,
    val description: String,
    /** 1, 2 или 3 — вариант плейсхолдера картинки */
    val imageStyle: Int,
    val isPopular: Boolean
)
