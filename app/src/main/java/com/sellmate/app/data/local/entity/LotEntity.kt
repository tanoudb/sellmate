package com.sellmate.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lots")
data class LotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val totalCostCents: Int,
    val quantity: Int,
    val purchasedAtEpochMs: Long
)
