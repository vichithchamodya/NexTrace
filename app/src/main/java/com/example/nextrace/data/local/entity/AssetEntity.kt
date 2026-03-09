package com.example.nextrace.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val assetId: String,
    val name: String,
    val category: String,
    val serialNumber: String,
    val siteLocation: String,
    val createdAt: Long,
    val updatedAt: Long,
    val photoPath: String? = null,
    val qrBarcode: String? = null,
    val isSynced: Boolean = false,
    val isDamaged: Boolean = false
)
