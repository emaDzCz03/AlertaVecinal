package com.example.alertavecinal.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Estado del mapa: reportes cercanos según los ajustes del usuario
data class MapUiState(
    val incidents: List<IncidentReport> = emptyList(),
    val radiusKm: Double = 5.0,
    val message: String? = null
)

// Coordenadas de prueba. Se reemplazarán por la ubicación GPS real.
private const val TEST_LATITUDE = 17.0
private const val TEST_LONGITUDE = -96.7

@HiltViewModel
class MapViewModel @Inject constructor(
    observePreferences: ObserveUserPreferencesUseCase,
    private val getNearby: GetNearbyIncidentsUseCase
) : ViewModel() {

    val state: StateFlow<MapUiState> = observePreferences()
        .flatMapLatest { prefs ->
            getNearby(TEST_LATITUDE, TEST_LONGITUDE, prefs.radiusKm, prefs.visibleCategories)
                .map { incidents -> MapUiState(incidents = incidents, radiusKm = prefs.radiusKm) }
                .catch { error ->
                    emit(MapUiState(radiusKm = prefs.radiusKm, message = "Error al cargar: ${error.message}"))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapUiState())

    val centerLatitude: Double get() = TEST_LATITUDE
    val centerLongitude: Double get() = TEST_LONGITUDE
}
