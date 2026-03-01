package com.example.nextrace.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "audits",
    foreignKeys = [ForeignKey(
        entity = AssetEntity::class,
        parentColumns = ["assetId"],
        childColumns = ["assetId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("assetId")]
)
data class AuditEntity(
    @PrimaryKey val auditId: String,
    val assetId: String,
    val verifiedAt: Long,
    val verifiedSite: String,
    val isSynced: Boolean = false
)

