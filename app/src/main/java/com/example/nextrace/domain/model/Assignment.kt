package com.example.nextrace.domain.model

data class Assignment(
    val assignmentId: String,
    val assetId: String,
    val assignedTo: String,
    val projectName: String,
    val assignedAt: Long,
    val returnedAt: Long? = null,
    val isSynced: Boolean = false
)

