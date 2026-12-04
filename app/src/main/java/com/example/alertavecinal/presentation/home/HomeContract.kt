package com.example.alertavecinal.presentation.home

import com.example.alertavecinal.domain.model.IncidentReport

// Estado de la pantalla de prueba (temporal, se reemplaza por el mapa)
data class HomeUiState(
    val isLoading: Boolean = false,
    val incidents: List<IncidentReport> = emptyList(),
    val message: String? = null
)

sealed interface HomeUiEvent {
    data object CreateTestReport : HomeUiEvent
    data object LoadNearby : HomeUiEvent
    data class Vote(val reportId: String) : HomeUiEvent
}
