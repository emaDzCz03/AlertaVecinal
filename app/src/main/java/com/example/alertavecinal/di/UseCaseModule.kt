package com.example.alertavecinal.di

import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.ConnectivityChecker
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.IncidentUpdates
import com.example.alertavecinal.domain.repository.LocationRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.repository.ReportOutbox
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import com.example.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ObserveIncidentChangesUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.domain.usecase.SignInUseCase
import com.example.alertavecinal.domain.usecase.SignUpUseCase
import com.example.alertavecinal.domain.usecase.SubmitReportUseCase
import com.example.alertavecinal.domain.usecase.SyncPendingReportsUseCase
import com.example.alertavecinal.domain.usecase.UpdatePreferencesUseCase
import com.example.alertavecinal.domain.usecase.VoteReportUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Los casos de uso son Kotlin puro (sin anotaciones de Hilt), así que se construyen aquí.
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideSignInUseCase(repository: AuthRepository): SignInUseCase = SignInUseCase(repository)

    @Provides
    fun provideSignUpUseCase(repository: AuthRepository): SignUpUseCase = SignUpUseCase(repository)

    @Provides
    fun provideCreateReportUseCase(repository: IncidentRepository): CreateReportUseCase =
        CreateReportUseCase(repository)

    @Provides
    fun provideGetNearbyIncidentsUseCase(repository: IncidentRepository): GetNearbyIncidentsUseCase =
        GetNearbyIncidentsUseCase(repository)

    @Provides
    fun provideVoteReportUseCase(repository: IncidentRepository): VoteReportUseCase =
        VoteReportUseCase(repository)

    @Provides
    fun provideObserveUserPreferencesUseCase(repository: PreferencesRepository): ObserveUserPreferencesUseCase =
        ObserveUserPreferencesUseCase(repository)

    @Provides
    fun provideUpdatePreferencesUseCase(repository: PreferencesRepository): UpdatePreferencesUseCase =
        UpdatePreferencesUseCase(repository)

    @Provides
    fun provideGetCurrentLocationUseCase(repository: LocationRepository): GetCurrentLocationUseCase =
        GetCurrentLocationUseCase(repository)

    @Provides
    fun provideSubmitReportUseCase(
        createReport: CreateReportUseCase,
        outbox: ReportOutbox,
        connectivity: ConnectivityChecker
    ): SubmitReportUseCase = SubmitReportUseCase(createReport, outbox, connectivity)

    @Provides
    fun provideSyncPendingReportsUseCase(
        createReport: CreateReportUseCase,
        outbox: ReportOutbox,
        connectivity: ConnectivityChecker
    ): SyncPendingReportsUseCase = SyncPendingReportsUseCase(createReport, outbox, connectivity)

    @Provides
    fun provideObserveIncidentChangesUseCase(updates: IncidentUpdates): ObserveIncidentChangesUseCase =
        ObserveIncidentChangesUseCase(updates)
}
