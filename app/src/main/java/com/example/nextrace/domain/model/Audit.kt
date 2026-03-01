package com.example.nextrace.domain.model

data class Audit(
    val auditId: String,
    val assetId: String,
    val verifiedAt: Long,
    val verifiedSite: String,
    val isSynced: Boolean = false
)

