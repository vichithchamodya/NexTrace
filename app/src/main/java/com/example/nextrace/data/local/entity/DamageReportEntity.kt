package com.example.nextrace.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "damage_reports")
data class DamageReportEntity(
    @PrimaryKey val reportId: String,
    val assetId: String,
    val assetName: String,
    val description: String,
    val status: String, // "PENDING" | "UNDER_REPAIR" | "REMOVED" | "RESTORED"
    val reportedAt: Long,
    val resolvedAt: Long? = null,
    val photoPath: String? = null,
    val isSynced: Boolean = false
)

