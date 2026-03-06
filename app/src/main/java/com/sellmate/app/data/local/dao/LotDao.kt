package com.sellmate.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sellmate.app.data.local.entity.LotAllocationEntity
import com.sellmate.app.data.local.entity.LotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LotDao {

    @Query("SELECT * FROM lots ORDER BY purchasedAtEpochMs DESC")
    fun observeLots(): Flow<List<LotEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLot(lot: LotEntity): Long

    @Query("SELECT * FROM lots WHERE id = :lotId LIMIT 1")
    suspend fun getLotById(lotId: Long): LotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllocations(allocations: List<LotAllocationEntity>)

    @Query("SELECT * FROM lot_allocations WHERE lotId = :lotId")
    suspend fun getAllocations(lotId: Long): List<LotAllocationEntity>
}
