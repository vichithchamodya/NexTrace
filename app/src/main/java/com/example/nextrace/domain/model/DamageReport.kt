package com.example.nextrace.domain.model

enum class DamageStatus { PENDING, UNDER_REPAIR, REMOVED, RESTORED }

data class DamageReport(
    val reportId: String,
    val assetId: String,
    val assetName: String,
    val description: String,
    val status: DamageStatus,
    val reportedAt: Long,
    val resolvedAt: Long? = null,
    val photoPath: String? = null,
    val isSynced: Boolean = false
)

