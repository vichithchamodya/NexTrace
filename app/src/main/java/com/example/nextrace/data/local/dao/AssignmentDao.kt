package com.example.nextrace.data.local.dao

import androidx.room.*
import com.example.nextrace.data.local.entity.AssignmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssignmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity)

    @Query("SELECT * FROM assignments WHERE assetId = :assetId ORDER BY assignedAt DESC")
    fun getAssignmentsByAsset(assetId: String): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE isSynced = 0")
    suspend fun getUnsyncedAssignments(): List<AssignmentEntity>

    @Query("UPDATE assignments SET isSynced = 1 WHERE assignmentId = :assignmentId")
    suspend fun markAsSynced(assignmentId: String)
}

