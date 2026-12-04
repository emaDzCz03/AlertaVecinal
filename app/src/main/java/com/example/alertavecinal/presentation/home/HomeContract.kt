package com.example.alertavecinal.presentation.home

import com.example.alertavecinal.domain.model.IncidentReport

// Estado de la lista de seguimiento
data class HomeUiState(
    val incidents: List<IncidentReport> = emptyList(),
    val isLocating: Boolean = false,
    val message: String? = null
)

sealed interface HomeUiEvent {
    data class Vote(val reportId: String) : HomeUiEvent
    data object RequestLocation : HomeUiEvent
}
