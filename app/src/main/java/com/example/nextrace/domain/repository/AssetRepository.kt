package com.example.nextrace.domain.repository

import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.model.Assignment
import com.example.nextrace.domain.model.Audit
import kotlinx.coroutines.flow.Flow

interface AssetRepository {
    fun getAllAssets(): Flow<List<Asset>>
    fun searchAssets(query: String): Flow<List<Asset>>
    suspend fun getAssetById(assetId: String): Asset?
    suspend fun addAsset(asset: Asset)
    suspend fun updateAsset(asset: Asset)
    suspend fun deleteAsset(assetId: String)
    fun getAssignmentsByAsset(assetId: String): Flow<List<Assignment>>
    suspend fun addAssignment(assignment: Assignment)
    fun getAuditsByAsset(assetId: String): Flow<List<Audit>>
    suspend fun addAudit(audit: Audit)
    suspend fun syncToFirestore()
    suspend fun setDamagedFlag(assetId: String, isDamaged: Boolean)
}
