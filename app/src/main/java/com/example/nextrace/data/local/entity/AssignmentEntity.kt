package com.example.nextrace.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assignments",
    foreignKeys = [ForeignKey(
        entity = AssetEntity::class,
        parentColumns = ["assetId"],
        childColumns = ["assetId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("assetId")]
)
data class AssignmentEntity(
    @PrimaryKey val assignmentId: String,
    val assetId: String,
    val assignedTo: String,
    val projectName: String,
    val assignedAt: Long,
    val returnedAt: Long? = null,
    val isSynced: Boolean = false
)

