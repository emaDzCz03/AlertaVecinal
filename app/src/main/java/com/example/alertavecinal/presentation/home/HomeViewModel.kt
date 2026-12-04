package com.example.alertavecinal.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.domain.usecase.VoteReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Cada cuánto se actualiza la lista (votos y estados)
private const val REFRESH_INTERVAL_MS = 30_000L

@HiltViewModel
class HomeViewModel @Inject constructor(
    observePreferences: ObserveUserPreferencesUseCase,
    private val getNearby: GetNearbyIncidentsUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val voteReport: VoteReportUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userLocation = MutableStateFlow<GeoLocation?>(null)
    private val locating = MutableStateFlow(false)
    private val feedback = MutableStateFlow<String?>(null)
    private val manualRefresh = MutableStateFlow(0)

    // Pulso inmediato y luego cada 30 segundos
    private val timerTicks = flow {
        while (true) {
            emit(Unit)
            delay(REFRESH_INTERVAL_MS)
        }
    }

    private val incidents = combine(
        observePreferences(), userLocation, timerTicks, manualRefresh
    ) { prefs, location, _, _ -> prefs to location }
        .flatMapLatest { (prefs, location) ->
            if (location == null) {
                flowOf(emptyList<IncidentReport>())
            } else {
                getNearby(location.latitude, location.longitude, prefs.radiusKm, prefs.visibleCategories)
                    .catch { error ->
                        feedback.value = "Error al cargar: ${error.message}"
                        emit(emptyList())
                    }
            }
        }

    val state: StateFlow<HomeUiState> = combine(incidents, locating, feedback) { list, isLocating, message ->
        HomeUiState(incidents = list, isLocating = isLocating, message = message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.RequestLocation -> refreshLocation()
            is HomeUiEvent.Vote -> vote(event.reportId)
        }
    }

    private fun refreshLocation() {
        viewModelScope.launch {
            locating.value = true
            getCurrentLocation()
                .onSuccess { userLocation.value = it; feedback.value = null }
                .onFailure { feedback.value = it.message }
            locating.value = false
        }
    }

    private fun vote(reportId: String) {
        viewModelScope.launch {
            val userId = authRepository.currentUserId()
            if (userId == null) {
                feedback.value = "Inicia sesión para votar"
                return@launch
            }
            voteReport(reportId, userId)
                .onSuccess {
                    feedback.value = "Voto registrado"
                    manualRefresh.update { it + 1 }
                }
                .onFailure { feedback.value = it.message ?: "No se pudo votar" }
        }
    }
}
