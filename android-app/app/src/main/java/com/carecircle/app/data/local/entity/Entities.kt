package com.carecircle.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_medicines")
data class CachedMedicineEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val elderlyId: String,
    val name: String,
    val dosage: String,
    val medicineType: String,
    val instructions: String?,
    val beforeAfterFood: String,
    val colorCode: String,
    val currentStock: Int,
    val reminderTimesFormatted: String // e.g. "08:00 AM, 08:00 PM"
)

@Entity(tableName = "cached_health_records")
data class CachedHealthRecordEntity(
    @PrimaryKey val id: String,
    val elderlyId: String,
    val metricType: String,
    val metricValue: Float,
    val secondaryValue: Float?,
    val unit: String,
    val recordedAt: String
)
