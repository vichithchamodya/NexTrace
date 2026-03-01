package com.example.nextrace.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.nextrace.data.local.dao.AssetDao
import com.example.nextrace.data.local.dao.AssignmentDao
import com.example.nextrace.data.local.dao.AuditDao
import com.example.nextrace.data.local.entity.AssetEntity
import com.example.nextrace.data.local.entity.AssignmentEntity
import com.example.nextrace.data.local.entity.AuditEntity

@Database(
    entities = [AssetEntity::class, AssignmentEntity::class, AuditEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NexTraceDatabase : RoomDatabase() {
    abstract fun assetDao(): AssetDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun auditDao(): AuditDao
}

