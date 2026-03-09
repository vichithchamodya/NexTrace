package com.example.nextrace.data.repository

import com.example.nextrace.data.local.dao.AssetDao
import com.example.nextrace.data.local.dao.AssignmentDao
import com.example.nextrace.data.local.dao.AuditDao
import com.example.nextrace.data.local.entity.toEntity
import com.example.nextrace.data.local.entity.toDomain
import com.example.nextrace.data.remote.FirestoreDataSource
import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.model.Assignment
import com.example.nextrace.domain.model.Audit
import com.example.nextrace.domain.repository.AssetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssetRepositoryImpl @Inject constructor(
    private val assetDao: AssetDao,
    private val assignmentDao: AssignmentDao,
    private val auditDao: AuditDao,
    private val firestoreDataSource: FirestoreDataSource
) : AssetRepository {

    override fun getAllAssets(): Flow<List<Asset>> =
        assetDao.getAllAssets().map { list -> list.map { it.toDomain() } }

    override fun searchAssets(query: String): Flow<List<Asset>> =
        assetDao.searchAssets(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getAssetById(assetId: String): Asset? =
        assetDao.getAssetById(assetId)?.toDomain()

    override suspend fun addAsset(asset: Asset) {
        assetDao.insertAsset(asset.toEntity())
    }

    override suspend fun updateAsset(asset: Asset) {
        assetDao.updateAsset(asset.toEntity())
    }

    override suspend fun deleteAsset(assetId: String) {
        assetDao.deleteAssetById(assetId)
    }

    override fun getAssignmentsByAsset(assetId: String): Flow<List<Assignment>> =
        assignmentDao.getAssignmentsByAsset(assetId).map { list -> list.map { it.toDomain() } }

    override suspend fun addAssignment(assignment: Assignment) {
        assignmentDao.insertAssignment(assignment.toEntity())
    }

    override fun getAuditsByAsset(assetId: String): Flow<List<Audit>> =
        auditDao.getAuditsByAsset(assetId).map { list -> list.map { it.toDomain() } }

    override suspend fun addAudit(audit: Audit) {
        auditDao.insertAudit(audit.toEntity())
    }

    override suspend fun syncToFirestore() {
        firestoreDataSource.syncAll()
    }

    override suspend fun setDamagedFlag(assetId: String, isDamaged: Boolean) {
        assetDao.setDamagedFlag(assetId, isDamaged)
    }
}
