package com.example.alertavecinal.di

import com.example.alertavecinal.data.connectivity.AndroidConnectivityChecker
import com.example.alertavecinal.data.local.prefs.PreferencesRepositoryImpl
import com.example.alertavecinal.data.location.AndroidLocationRepository
import com.example.alertavecinal.data.media.AndroidMediaRepository
import com.example.alertavecinal.data.media.HttpPhotoLoader
import com.example.alertavecinal.data.outbox.RoomReportOutbox
import com.example.alertavecinal.data.realtime.SupabaseIncidentUpdates
import com.example.alertavecinal.data.repository.SupabaseAuthRepository
import com.example.alertavecinal.data.repository.SupabaseIncidentRepository
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.ConnectivityChecker
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.IncidentUpdates
import com.example.alertavecinal.domain.repository.LocationRepository
import com.example.alertavecinal.domain.repository.MediaRepository
import com.example.alertavecinal.domain.repository.PhotoLoader
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.repository.ReportOutbox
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

    @Binds
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository

    @Binds
    abstract fun bindLocationRepository(impl: AndroidLocationRepository): LocationRepository

    @Binds
    abstract fun bindMediaRepository(impl: AndroidMediaRepository): MediaRepository

    @Binds
    abstract fun bindReportOutbox(impl: RoomReportOutbox): ReportOutbox

    @Binds
    abstract fun bindConnectivityChecker(impl: AndroidConnectivityChecker): ConnectivityChecker

    @Binds
    abstract fun bindPhotoLoader(impl: HttpPhotoLoader): PhotoLoader

    @Binds
    abstract fun bindIncidentUpdates(impl: SupabaseIncidentUpdates): IncidentUpdates
}
