package com.sellmate.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sellmate.app.domain.model.Platform

@Entity(
    tableName = "publications",
    foreignKeys = [
        ForeignKey(
            entity = ArticleEntity::class,
            parentColumns = ["id"],
            childColumns = ["articleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["articleId"]),
        Index(value = ["platform"])
    ]
)
data class PublicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val articleId: Long,
    val platform: Platform,
    val publishedAtEpochMs: Long,
    val publishedPriceCents: Int,
    val isActive: Boolean = true,
    val externalUrl: String? = null,
    val lastUpdatedEpochMs: Long = publishedAtEpochMs
)
