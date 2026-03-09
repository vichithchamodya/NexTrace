package com.example.nextrace.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nextrace.data.local.dao.AssetDao
import com.example.nextrace.data.local.dao.AssignmentDao
import com.example.nextrace.data.local.dao.AuditDao
import com.example.nextrace.data.local.dao.DamageReportDao
import com.example.nextrace.data.local.entity.AssetEntity
import com.example.nextrace.data.local.entity.AssignmentEntity
import com.example.nextrace.data.local.entity.AuditEntity
import com.example.nextrace.data.local.entity.DamageReportEntity

@Database(
    entities = [AssetEntity::class, AssignmentEntity::class, AuditEntity::class, DamageReportEntity::class],
    version = 4,
    exportSchema = false
)
abstract class NexTraceDatabase : RoomDatabase() {
    abstract fun assetDao(): AssetDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun auditDao(): AuditDao
    abstract fun damageReportDao(): DamageReportDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `damage_reports` (
                        `reportId` TEXT NOT NULL,
                        `assetId` TEXT NOT NULL,
                        `assetName` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `reportedAt` INTEGER NOT NULL,
                        `resolvedAt` INTEGER,
                        `isSynced` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`reportId`)
                    )"""
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `assets` ADD COLUMN `isDamaged` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `damage_reports` ADD COLUMN `photoPath` TEXT")
            }
        }
    }
}
