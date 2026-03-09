package com.example.nextrace.di

import com.example.nextrace.data.repository.AssetRepositoryImpl
import com.example.nextrace.data.repository.AuthRepositoryImpl
import com.example.nextrace.data.repository.DamageRepositoryImpl
import com.example.nextrace.domain.repository.AssetRepository
import com.example.nextrace.domain.repository.AuthRepository
import com.example.nextrace.domain.repository.DamageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAssetRepository(impl: AssetRepositoryImpl): AssetRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindDamageRepository(impl: DamageRepositoryImpl): DamageRepository
}
