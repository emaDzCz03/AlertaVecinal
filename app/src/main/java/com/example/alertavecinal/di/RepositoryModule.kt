package com.example.alertavecinal.di

import com.example.alertavecinal.data.repository.SupabaseAuthRepository
import com.example.alertavecinal.data.repository.SupabaseIncidentRepository
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Une los contratos del dominio con sus implementaciones. Los ViewModels solo conocen las interfaces.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindIncidentRepository(impl: SupabaseIncidentRepository): IncidentRepository

    @Binds
    abstract fun bindAuthRepository(impl: SupabaseAuthRepository): AuthRepository
}
