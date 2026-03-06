package com.sellmate.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sellmate.app.data.local.entity.ListingPriceEntity

@Dao
interface ListingPriceDao {

    @Query("SELECT * FROM listing_prices WHERE articleId = :articleId")
    suspend fun getForArticle(articleId: Long): List<ListingPriceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(prices: List<ListingPriceEntity>)

    @Query("DELETE FROM listing_prices WHERE articleId = :articleId")
    suspend fun deleteForArticle(articleId: Long)
}
