package com.sellmate.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sellmate.app.data.local.entity.PublicationEntity

@Dao
interface PublicationDao {

    @Query("SELECT * FROM publications")
    suspend fun getAll(): List<PublicationEntity>

    @Query("SELECT * FROM publications WHERE articleId = :articleId ORDER BY publishedAtEpochMs DESC")
    suspend fun getForArticle(articleId: Long): List<PublicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(publication: PublicationEntity): Long

    @Query("SELECT COALESCE(SUM(publishedPriceCents), 0) FROM publications WHERE isActive = 0")
    suspend fun totalSoldCents(): Long
}
