package com.example.nextrace.data.repository

import com.example.nextrace.data.local.dao.AssetDao
import com.example.nextrace.data.local.dao.DamageReportDao
import com.example.nextrace.data.local.entity.toDomain
import com.example.nextrace.data.local.entity.toEntity
import com.example.nextrace.domain.model.DamageReport
import com.example.nextrace.domain.model.DamageStatus
import com.example.nextrace.domain.repository.DamageRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DamageRepositoryImpl @Inject constructor(
    private val damageReportDao: DamageReportDao,
    private val assetDao: AssetDao,
    private val firestore: FirebaseFirestore
) : DamageRepository {

    override fun getAllReports(): Flow<List<DamageReport>> =
        damageReportDao.getAllReports().map { it.map { e -> e.toDomain() } }

    override fun getActiveDamageReports(): Flow<List<DamageReport>> =
        damageReportDao.getActiveDamageReports().map { it.map { e -> e.toDomain() } }

    override fun getReportsByAsset(assetId: String): Flow<List<DamageReport>> =
        damageReportDao.getReportsByAsset(assetId).map { it.map { e -> e.toDomain() } }

    override suspend fun reportDamage(report: DamageReport) {
        damageReportDao.insertReport(report.toEntity())
        // Mark the asset as damaged so it's disabled in the list
        assetDao.setDamagedFlag(report.assetId, true)
    }

    override suspend fun updateStatus(reportId: String, status: DamageStatus) {
        val resolvedAt = if (status == DamageStatus.REMOVED || status == DamageStatus.UNDER_REPAIR)
            System.currentTimeMillis() else null
        damageReportDao.updateStatus(reportId, status.name, resolvedAt)
    }

    override suspend fun restoreAsset(reportId: String, assetId: String) {
        val resolvedAt = System.currentTimeMillis()
        damageReportDao.updateStatus(reportId, DamageStatus.RESTORED.name, resolvedAt)
        // Clear the damaged flag so asset is active again
        assetDao.setDamagedFlag(assetId, false)
    }

    override suspend fun syncToFirestore() {
        val unsynced = damageReportDao.getUnsyncedReports()
        for (entity in unsynced) {
            firestore.collection("damage_reports")
                .document(entity.reportId)
                .set(
                    mapOf(
                        "reportId" to entity.reportId,
                        "assetId" to entity.assetId,
                        "assetName" to entity.assetName,
                        "description" to entity.description,
                        "status" to entity.status,
                        "reportedAt" to entity.reportedAt,
                        "resolvedAt" to entity.resolvedAt
                    )
                ).await()
            damageReportDao.markAsSynced(entity.reportId)
        }
    }
}

