package com.example.nextrace.data.local.dao

import androidx.room.*
import com.example.nextrace.data.local.entity.AuditEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudit(audit: AuditEntity)

    @Query("SELECT * FROM audits WHERE assetId = :assetId ORDER BY verifiedAt DESC")
    fun getAuditsByAsset(assetId: String): Flow<List<AuditEntity>>

    @Query("SELECT * FROM audits WHERE isSynced = 0")
    suspend fun getUnsyncedAudits(): List<AuditEntity>

    @Query("UPDATE audits SET isSynced = 1 WHERE auditId = :auditId")
    suspend fun markAsSynced(auditId: String)
}

