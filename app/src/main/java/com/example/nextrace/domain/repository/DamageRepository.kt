package com.example.nextrace.domain.repository

import com.example.nextrace.domain.model.DamageReport
import com.example.nextrace.domain.model.DamageStatus
import kotlinx.coroutines.flow.Flow

interface DamageRepository {
    fun getAllReports(): Flow<List<DamageReport>>
    fun getActiveDamageReports(): Flow<List<DamageReport>>
    fun getReportsByAsset(assetId: String): Flow<List<DamageReport>>
    suspend fun reportDamage(report: DamageReport)
    suspend fun updateStatus(reportId: String, status: DamageStatus)
    suspend fun restoreAsset(reportId: String, assetId: String)
    suspend fun syncToFirestore()
}

