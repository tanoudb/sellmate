package com.sellmate.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.sellmate.app.data.local.ArticleWithRelations
import com.sellmate.app.data.local.entity.ArticleEntity
import com.sellmate.app.domain.model.ArticleStatus
import com.sellmate.app.domain.model.Platform
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Transaction
    @Query(
        """
        SELECT * FROM articles
        WHERE (
            :searchText = ''
            OR internalReference LIKE '%' || :searchText || '%'
            OR title LIKE '%' || :searchText || '%'
            OR categoryCode LIKE '%' || :searchText || '%'
        )
        AND (:categoryCode IS NULL OR categoryCode = :categoryCode)
        AND (:status IS NULL OR status = :status)
        AND (
            :publishedOn IS NULL OR EXISTS(
                SELECT 1 FROM publications p
                WHERE p.articleId = articles.id
                AND p.platform = :publishedOn
            )
        )
        AND (
            :minTargetPriceCents IS NULL OR EXISTS(
                SELECT 1 FROM listing_prices lp
                WHERE lp.articleId = articles.id
                AND lp.targetPriceCents >= :minTargetPriceCents
            )
        )
        AND (
            :maxTargetPriceCents IS NULL OR EXISTS(
                SELECT 1 FROM listing_prices lp
                WHERE lp.articleId = articles.id
                AND lp.targetPriceCents <= :maxTargetPriceCents
            )
        )
        ORDER BY createdAtEpochMs DESC
        """
    )
    fun observeArticles(
        searchText: String,
        categoryCode: String?,
        status: ArticleStatus?,
        publishedOn: Platform?,
        minTargetPriceCents: Int?,
        maxTargetPriceCents: Int?
    ): Flow<List<ArticleWithRelations>>

    @Transaction
    @Query("SELECT * FROM articles WHERE id = :articleId")
    suspend fun getArticleById(articleId: Long): ArticleWithRelations?

    @Transaction
    @Query("SELECT * FROM articles WHERE id = :articleId")
    fun observeArticleById(articleId: Long): Flow<ArticleWithRelations?>

    @Query("SELECT * FROM articles WHERE id = :articleId")
    suspend fun getByIdRaw(articleId: Long): ArticleEntity?

    @Query("SELECT internalReference FROM articles WHERE categoryCode = :categoryCode")
    suspend fun getReferencesForCategory(categoryCode: String): List<String>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(article: ArticleEntity): Long

    @Update
    suspend fun update(article: ArticleEntity)

    @Query("UPDATE articles SET status = :status, updatedAtEpochMs = :updatedAt WHERE id = :articleId")
    suspend fun updateStatus(articleId: Long, status: ArticleStatus, updatedAt: Long)

    @Query("DELETE FROM articles WHERE id = :articleId")
    suspend fun delete(articleId: Long)

    @Query("SELECT COALESCE(SUM(purchasePriceCents), 0) FROM articles")
    suspend fun totalInvestedCents(): Long

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun countAll(): Long

    @Query("SELECT COUNT(*) FROM articles WHERE status = 'SOLD'")
    suspend fun countSold(): Long

    @Query("SELECT COUNT(*) FROM articles WHERE status = :status")
    suspend fun countByStatus(status: ArticleStatus): Long

}
