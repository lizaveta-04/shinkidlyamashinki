package com.shinki.store.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoriteDao {

    @Query("SELECT productId FROM favorite_items")
    suspend fun getAllProductIds(): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavoriteItem)

    @Query("DELETE FROM favorite_items WHERE productId = :productId")
    suspend fun deleteByProductId(productId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_items WHERE productId = :productId)")
    suspend fun isFavorite(productId: Long): Boolean
}
