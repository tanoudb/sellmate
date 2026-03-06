package com.sellmate.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.sellmate.app.domain.model.Platform

@Entity(
    tableName = "listing_prices",
    primaryKeys = ["articleId", "platform"],
    foreignKeys = [
        ForeignKey(
            entity = ArticleEntity::class,
            parentColumns = ["id"],
            childColumns = ["articleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["platform"])
    ]
)
data class ListingPriceEntity(
    val articleId: Long,
    val platform: Platform,
    val targetPriceCents: Int
)
