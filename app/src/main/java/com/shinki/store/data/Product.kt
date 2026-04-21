package com.shinki.store.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: Long,
    val name: String,
    val priceRub: Int,
    val description: String,
    val imageStyle: Int,
    val isPopular: Boolean
)
