package com.example.nextrace.data.local.dao

import androidx.room.*
import com.example.nextrace.data.local.entity.AssetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {

    @Query("SELECT * FROM assets ORDER BY createdAt DESC")
    fun getAllAssets(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE assetId = :assetId")
    suspend fun getAssetById(assetId: String): AssetEntity?

    @Query("""
        SELECT * FROM assets WHERE
        name LIKE '%' || :query || '%' OR
        serialNumber LIKE '%' || :query || '%' OR
        qrBarcode LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun searchAssets(query: String): Flow<List<AssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: AssetEntity)

    @Update
    suspend fun updateAsset(asset: AssetEntity)

    @Delete
    suspend fun deleteAsset(asset: AssetEntity)

    @Query("DELETE FROM assets WHERE assetId = :assetId")
    suspend fun deleteAssetById(assetId: String)

    @Query("SELECT * FROM assets WHERE isSynced = 0")
    suspend fun getUnsyncedAssets(): List<AssetEntity>

    @Query("UPDATE assets SET isSynced = 1 WHERE assetId = :assetId")
    suspend fun markAsSynced(assetId: String)

    @Query("UPDATE assets SET isDamaged = :isDamaged, isSynced = 0 WHERE assetId = :assetId")
    suspend fun setDamagedFlag(assetId: String, isDamaged: Boolean)
}
