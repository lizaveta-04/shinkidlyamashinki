package com.shinki.store.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllOrderedByName(): List<Product>

    @Query("SELECT * FROM products ORDER BY priceRub ASC")
    suspend fun getAllOrderedByPriceAsc(): List<Product>

    @Query("SELECT * FROM products ORDER BY priceRub DESC")
    suspend fun getAllOrderedByPriceDesc(): List<Product>

    @Query("SELECT * FROM products WHERE isPopular = 1 ORDER BY id ASC")
    suspend fun getPopular(): List<Product>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): Product?

    @Query(
        "SELECT * FROM products WHERE name LIKE '%' || :q || '%' COLLATE NOCASE ORDER BY name COLLATE NOCASE ASC"
    )
    suspend fun search(q: String): List<Product>

    @Query("SELECT * FROM products WHERE id IN (:ids) ORDER BY name COLLATE NOCASE ASC")
    suspend fun getByIds(ids: List<Long>): List<Product>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<Product>)
}
