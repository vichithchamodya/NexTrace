package com.example.nextrace.data.remote

import com.example.nextrace.data.local.dao.AssetDao
import com.example.nextrace.data.local.dao.AssignmentDao
import com.example.nextrace.data.local.dao.AuditDao
import com.example.nextrace.data.local.entity.toDomain
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val assetDao: AssetDao,
    private val assignmentDao: AssignmentDao,
    private val auditDao: AuditDao
) {

    suspend fun syncAll() {
        syncAssets()
        syncAssignments()
        syncAudits()
    }

    private suspend fun syncAssets() {
        val unsynced = assetDao.getUnsyncedAssets()
        for (entity in unsynced) {
            val asset = entity.toDomain()
            val docRef = firestore.collection("assets").document(asset.assetId)
            val snapshot = docRef.get().await()
            val remoteUpdatedAt = snapshot.getLong("updatedAt") ?: 0L
            if (asset.updatedAt >= remoteUpdatedAt) {
                docRef.set(
                    mapOf(
                        "assetId" to asset.assetId,
                        "name" to asset.name,
                        "category" to asset.category,
                        "serialNumber" to asset.serialNumber,
                        "siteLocation" to asset.siteLocation,
                        "createdAt" to asset.createdAt,
                        "updatedAt" to asset.updatedAt,
                        "qrBarcode" to asset.qrBarcode,
                        "photoPath" to asset.photoPath
                    )
                ).await()
                assetDao.markAsSynced(asset.assetId)
            }
        }
    }

    private suspend fun syncAssignments() {
        val unsynced = assignmentDao.getUnsyncedAssignments()
        for (entity in unsynced) {
            val assignment = entity.toDomain()
            firestore.collection("assignments")
                .document(assignment.assignmentId)
                .set(
                    mapOf(
                        "assignmentId" to assignment.assignmentId,
                        "assetId" to assignment.assetId,
                        "assignedTo" to assignment.assignedTo,
                        "projectName" to assignment.projectName,
                        "assignedAt" to assignment.assignedAt,
                        "returnedAt" to assignment.returnedAt
                    )
                ).await()
            assignmentDao.markAsSynced(assignment.assignmentId)
        }
    }

    private suspend fun syncAudits() {
        val unsynced = auditDao.getUnsyncedAudits()
        for (entity in unsynced) {
            val audit = entity.toDomain()
            firestore.collection("audits")
                .document(audit.auditId)
                .set(
                    mapOf(
                        "auditId" to audit.auditId,
                        "assetId" to audit.assetId,
                        "verifiedAt" to audit.verifiedAt,
                        "verifiedSite" to audit.verifiedSite
                    )
                ).await()
            auditDao.markAsSynced(audit.auditId)
        }
    }
}

