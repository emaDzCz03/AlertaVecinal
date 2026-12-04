package com.example.alertavecinal.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MapUiState(
    val incidents: List<IncidentReport> = emptyList(),
    val radiusKm: Double = 5.0,
    val userLocation: GeoLocation? = null,
    val isLocating: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    observePreferences: ObserveUserPreferencesUseCase,
    private val getNearby: GetNearbyIncidentsUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase
) : ViewModel() {

    private val userLocation = MutableStateFlow<GeoLocation?>(null)
    private val locating = MutableStateFlow(false)
    private val locationError = MutableStateFlow<String?>(null)

    // Reportes cercanos a la ubicación real, filtrados por los ajustes del usuario
    private val nearby = combine(observePreferences(), userLocation) { prefs, location ->
        prefs to location
    }.flatMapLatest { (prefs, location) ->
        if (location == null) {
            flowOf(MapUiState(radiusKm = prefs.radiusKm))
        } else {
            getNearby(location.latitude, location.longitude, prefs.radiusKm, prefs.visibleCategories)
                .map { incidents ->
                    MapUiState(incidents = incidents, radiusKm = prefs.radiusKm, userLocation = location)
                }
                .catch { error ->
                    emit(
                        MapUiState(
                            radiusKm = prefs.radiusKm,
                            userLocation = location,
                            message = "Error al cargar: ${error.message}"
                        )
                    )
                }
        }
    }

    val state: StateFlow<MapUiState> = combine(nearby, locating, locationError) { base, isLocating, error ->
        base.copy(isLocating = isLocating, message = error ?: base.message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapUiState())

    // Llamado desde la pantalla cuando el usuario responde al diálogo de permisos
    fun onPermissionResult(granted: Boolean) {
        if (granted) {
            refreshLocation()
        } else {
            locationError.value = "Sin permiso de ubicación no podemos mostrar reportes cercanos"
        }
    }

    fun refreshLocation() {
        viewModelScope.launch {
            locating.value = true
            locationError.value = null
            getCurrentLocation()
                .onSuccess { userLocation.value = it }
                .onFailure { locationError.value = it.message ?: "No se pudo obtener tu ubicación" }
            locating.value = false
        }
    }
}
