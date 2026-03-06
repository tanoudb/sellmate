package com.sellmate.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sellmate.app.domain.model.ArticleCondition
import com.sellmate.app.domain.model.ArticleStatus

@Entity(
    tableName = "articles",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["code"],
            childColumns = ["categoryCode"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = LotEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceLotId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["internalReference"], unique = true),
        Index(value = ["categoryCode"]),
        Index(value = ["status"]),
        Index(value = ["sourceLotId"])
    ]
)
data class ArticleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val internalReference: String,
    val title: String,
    val description: String,
    val categoryCode: String,
    val condition: ArticleCondition,
    val internalNotes: String,
    val status: ArticleStatus = ArticleStatus.IN_STOCK,
    val purchasePriceCents: Int,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val sourceLotId: Long? = null
)
