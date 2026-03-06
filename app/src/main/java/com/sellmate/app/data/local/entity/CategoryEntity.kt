package com.sellmate.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val code: String,
    val label: String,
    val isSystem: Boolean = false,
    val isActive: Boolean = true
)
