package com.example.nextrace.domain.model

data class Asset(
    val assetId: String,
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
