package com.example.alertavecinal.di

import com.example.alertavecinal.data.repository.SupabaseIncidentRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Une el contrato del dominio con su implementación. Los ViewModels solo conocen IncidentRepository.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindIncidentRepository(impl: SupabaseIncidentRepository): IncidentRepository
}
