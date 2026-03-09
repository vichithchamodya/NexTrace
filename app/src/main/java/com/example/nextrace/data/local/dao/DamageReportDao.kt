package com.example.nextrace.data.local.dao

import androidx.room.*
import com.example.nextrace.data.local.entity.DamageReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DamageReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: DamageReportEntity)

    @Query("SELECT * FROM damage_reports ORDER BY reportedAt DESC")
    fun getAllReports(): Flow<List<DamageReportEntity>>

    @Query("SELECT * FROM damage_reports WHERE assetId = :assetId ORDER BY reportedAt DESC")
    fun getReportsByAsset(assetId: String): Flow<List<DamageReportEntity>>

    @Query("SELECT * FROM damage_reports WHERE reportId = :reportId")
    suspend fun getReportById(reportId: String): DamageReportEntity?

    @Query("SELECT * FROM damage_reports WHERE status != 'REMOVED' ORDER BY reportedAt DESC")
    fun getActiveDamageReports(): Flow<List<DamageReportEntity>>

    @Query("UPDATE damage_reports SET status = :status, resolvedAt = :resolvedAt, isSynced = 0 WHERE reportId = :reportId")
    suspend fun updateStatus(reportId: String, status: String, resolvedAt: Long?)

    @Query("SELECT * FROM damage_reports WHERE isSynced = 0")
    suspend fun getUnsyncedReports(): List<DamageReportEntity>

    @Query("UPDATE damage_reports SET isSynced = 1 WHERE reportId = :reportId")
    suspend fun markAsSynced(reportId: String)

    @Query("DELETE FROM damage_reports WHERE reportId = :reportId")
    suspend fun deleteReport(reportId: String)
}

