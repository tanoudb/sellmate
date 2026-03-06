package com.sellmate.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "lot_allocations",
    primaryKeys = ["lotId", "articleId"],
    foreignKeys = [
        ForeignKey(
            entity = LotEntity::class,
            parentColumns = ["id"],
            childColumns = ["lotId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ArticleEntity::class,
            parentColumns = ["id"],
            childColumns = ["articleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["articleId"])
    ]
)
data class LotAllocationEntity(
    val lotId: Long,
    val articleId: Long,
    val allocatedCostCents: Int,
    val manual: Boolean = false
)
