package com.example.nextrace.data.local.entity

import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.model.Assignment
import com.example.nextrace.domain.model.Audit
import com.example.nextrace.domain.model.DamageReport
import com.example.nextrace.domain.model.DamageStatus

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
    isSynced = isSynced,
    isDamaged = isDamaged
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
    isSynced = isSynced,
    isDamaged = isDamaged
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

fun DamageReportEntity.toDomain() = DamageReport(
    reportId = reportId,
    assetId = assetId,
    assetName = assetName,
    description = description,
    status = DamageStatus.valueOf(status),
    reportedAt = reportedAt,
    resolvedAt = resolvedAt,
    photoPath = photoPath,
    isSynced = isSynced
)

fun DamageReport.toEntity() = DamageReportEntity(
    reportId = reportId,
    assetId = assetId,
    assetName = assetName,
    description = description,
    status = status.name,
    reportedAt = reportedAt,
    resolvedAt = resolvedAt,
    photoPath = photoPath,
    isSynced = isSynced
)
