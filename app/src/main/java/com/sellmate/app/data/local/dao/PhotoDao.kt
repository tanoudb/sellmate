package com.sellmate.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sellmate.app.data.local.entity.PhotoEntity

@Dao
interface PhotoDao {

    @Query("SELECT * FROM photos WHERE articleId = :articleId ORDER BY position ASC")
    suspend fun getForArticle(articleId: Long): List<PhotoEntity>

    @Query("SELECT COUNT(*) FROM photos WHERE articleId = :articleId")
    suspend fun countForArticle(articleId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(photos: List<PhotoEntity>)

    @Query("DELETE FROM photos WHERE articleId = :articleId")
    suspend fun deleteForArticle(articleId: Long)
}
