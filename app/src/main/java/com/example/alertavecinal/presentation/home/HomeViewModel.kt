package com.example.alertavecinal.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.VoteReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Coordenadas de prueba. Cámbialas por tu zona antes de probar.
private const val TEST_LATITUDE = 17.0
private const val TEST_LONGITUDE = -96.7
private const val TEST_RADIUS_KM = 5.0

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val createReport: CreateReportUseCase,
    private val getNearby: GetNearbyIncidentsUseCase,
    private val voteReport: VoteReportUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun onEvent(event: HomeUiEvent) {
        viewModelScope.launch {
            when (event) {
                HomeUiEvent.CreateTestReport -> createTestReport()
                HomeUiEvent.LoadNearby -> loadNearby()
                is HomeUiEvent.Vote -> vote(event.reportId)
            }
        }
    }

    private suspend fun createTestReport() {
        _state.update { it.copy(isLoading = true, message = null) }
        // El autor real lo asigna el repositorio con la sesión activa (lo exige RLS)
        val report = IncidentReport(
            title = "Prueba de conexión",
            description = "Reporte creado desde la pantalla de prueba de la app",
            category = Category.OTRO,
            latitude = TEST_LATITUDE,
            longitude = TEST_LONGITUDE,
            authorId = ""
        )
        createReport(report, null)
            .onSuccess { id -> _state.update { it.copy(message = "Reporte creado: $id") } }
            .onFailure { error -> _state.update { it.copy(message = "Error al crear: ${error.message}") } }
        loadNearby()
    }

    private suspend fun loadNearby() {
        _state.update { it.copy(isLoading = true) }
        try {
            getNearby(TEST_LATITUDE, TEST_LONGITUDE, TEST_RADIUS_KM, Category.entries.toSet())
                .collect { list ->
                    _state.update { it.copy(incidents = list, isLoading = false) }
                }
            _state.update { it.copy(isLoading = false) }
        } catch (e: Exception) {
            _state.update { it.copy(isLoading = false, message = "Error al cargar: ${e.message}") }
        }
    }

    private suspend fun vote(reportId: String) {
        val userId = authRepository.currentUserId()
        if (userId == null) {
            _state.update { it.copy(message = "Inicia sesión para votar") }
            return
        }
        voteReport(reportId, userId)
            .onSuccess { _state.update { it.copy(message = "Voto registrado") } }
            .onFailure { error -> _state.update { it.copy(message = error.message) } }
        loadNearby()
    }
}
