package com.example.alertavecinal.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ObserveIncidentChangesUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.domain.usecase.UpdatePreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Refresco de respaldo por si Realtime no está disponible
private const val REFRESH_INTERVAL_MS = 30_000L

data class MapUiState(
    val incidents: List<IncidentReport> = emptyList(),
    val radiusKm: Double = 5.0,
    val visibleCategories: Set<Category> = Category.entries.toSet(),
    val userLocation: GeoLocation? = null,
    val isLocating: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val observePreferences: ObserveUserPreferencesUseCase,
    private val getNearby: GetNearbyIncidentsUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val updatePreferences: UpdatePreferencesUseCase,
    observeChanges: ObserveIncidentChangesUseCase
) : ViewModel() {

    private val userLocation = MutableStateFlow<GeoLocation?>(null)
    private val locating = MutableStateFlow(false)
    private val locationError = MutableStateFlow<String?>(null)

    private val timerTicks: Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(REFRESH_INTERVAL_MS)
        }
    }
    private val refreshTicks: Flow<Unit> = merge(timerTicks, observeChanges())

    private val nearby = combine(observePreferences(), userLocation, refreshTicks) { prefs, location, _ ->
        prefs to location
    }.flatMapLatest { (prefs, location) ->
        if (location == null) {
            flowOf(MapUiState(radiusKm = prefs.radiusKm, visibleCategories = prefs.visibleCategories))
        } else {
            getNearby(location.latitude, location.longitude, prefs.radiusKm, prefs.visibleCategories)
                .map { incidents ->
                    MapUiState(
                        incidents = incidents,
                        radiusKm = prefs.radiusKm,
                        visibleCategories = prefs.visibleCategories,
                        userLocation = location
                    )
                }
                .catch { error ->
                    emit(
                        MapUiState(
                            radiusKm = prefs.radiusKm,
                            visibleCategories = prefs.visibleCategories,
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

    // Activa o desactiva una categoría; se guarda en los mismos ajustes que la pantalla de Ajustes
    fun toggleCategory(category: Category) {
        viewModelScope.launch {
            val current = state.value.visibleCategories
            val updated = if (category in current) current - category else current + category
            updatePreferences.setVisibleCategories(updated)
                .onFailure { locationError.value = it.message }
        }
    }
}
