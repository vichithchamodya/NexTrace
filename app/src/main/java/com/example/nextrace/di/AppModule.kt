package com.example.nextrace.di

import android.content.Context
import androidx.room.Room
import com.example.nextrace.data.local.NexTraceDatabase
import com.example.nextrace.data.local.dao.AssetDao
import com.example.nextrace.data.local.dao.AssignmentDao
import com.example.nextrace.data.local.dao.AuditDao
import com.example.nextrace.data.local.dao.DamageReportDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NexTraceDatabase =
        Room.databaseBuilder(
            context,
            NexTraceDatabase::class.java,
            "nextrace_db"
        )
            .addMigrations(NexTraceDatabase.MIGRATION_1_2, NexTraceDatabase.MIGRATION_2_3, NexTraceDatabase.MIGRATION_3_4)
            .build()

    @Provides
    fun provideAssetDao(db: NexTraceDatabase): AssetDao = db.assetDao()

    @Provides
    fun provideAssignmentDao(db: NexTraceDatabase): AssignmentDao = db.assignmentDao()

    @Provides
    fun provideAuditDao(db: NexTraceDatabase): AuditDao = db.auditDao()

    @Provides
    fun provideDamageReportDao(db: NexTraceDatabase): DamageReportDao = db.damageReportDao()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
