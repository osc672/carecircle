package com.carecircle.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.carecircle.app.data.local.entity.CachedMedicineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM cached_medicines WHERE elderlyId = :elderlyId")
    fun getMedicinesForElderly(elderlyId: String): Flow<List<CachedMedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<CachedMedicineEntity>)

    @Query("DELETE FROM cached_medicines WHERE familyId = :familyId")
    suspend fun clearFamilyMedicines(familyId: String)
}
