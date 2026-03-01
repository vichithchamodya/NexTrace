package com.example.nextrace.data.local.entity

import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.model.Assignment
import com.example.nextrace.domain.model.Audit

fun AssetEntity.toDomain() = Asset(
    assetId = assetId,
    name = name,
    category = category,
    serialNumber = serialNumber,
    siteLocation = siteLocation,
    createdAt = createdAt,
    updatedAt = updatedAt,
    photoPath = photoPath,
    qrBarcode = qrBarcode,
    isSynced = isSynced
)

fun Asset.toEntity() = AssetEntity(
    assetId = assetId,
    name = name,
    category = category,
    serialNumber = serialNumber,
    siteLocation = siteLocation,
    createdAt = createdAt,
    updatedAt = updatedAt,
    photoPath = photoPath,
    qrBarcode = qrBarcode,
    isSynced = isSynced
)

fun AssignmentEntity.toDomain() = Assignment(
    assignmentId = assignmentId,
    assetId = assetId,
    assignedTo = assignedTo,
    projectName = projectName,
    assignedAt = assignedAt,
    returnedAt = returnedAt,
    isSynced = isSynced
)

fun Assignment.toEntity() = AssignmentEntity(
    assignmentId = assignmentId,
    assetId = assetId,
    assignedTo = assignedTo,
    projectName = projectName,
    assignedAt = assignedAt,
    returnedAt = returnedAt,
    isSynced = isSynced
)

fun AuditEntity.toDomain() = Audit(
    auditId = auditId,
    assetId = assetId,
    verifiedAt = verifiedAt,
    verifiedSite = verifiedSite,
    isSynced = isSynced
)

fun Audit.toEntity() = AuditEntity(
    auditId = auditId,
    assetId = assetId,
    verifiedAt = verifiedAt,
    verifiedSite = verifiedSite,
    isSynced = isSynced
)

