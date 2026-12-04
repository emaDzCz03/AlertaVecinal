package com.example.alertavecinal.presentation.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.MediaRepository
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import com.example.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val createReport: CreateReportUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ReportUiState())
    val state: StateFlow<ReportUiState> = _state.asStateFlow()

    fun onEvent(event: ReportUiEvent) {
        when (event) {
            is ReportUiEvent.TitleChanged ->
                _state.update { it.copy(title = event.value, message = null) }
            is ReportUiEvent.DescriptionChanged ->
                _state.update { it.copy(description = event.value, message = null) }
            is ReportUiEvent.CategorySelected ->
                _state.update { it.copy(category = event.category) }
            is ReportUiEvent.PhotoPicked ->
                _state.update { it.copy(photoUri = event.uri) }
            ReportUiEvent.RequestLocation -> refreshLocation()
            ReportUiEvent.Submit -> submit()
        }
    }

    private fun refreshLocation() {
        viewModelScope.launch {
            _state.update { it.copy(isLocating = true, message = null) }
            getCurrentLocation()
                .onSuccess { location -> _state.update { it.copy(location = location, isLocating = false) } }
                .onFailure { error -> _state.update { it.copy(isLocating = false, message = error.message) } }
        }
    }

    private fun submit() {
        val current = _state.value
        val location = current.location
        if (location == null) {
            _state.update { it.copy(message = "Aún no tenemos tu ubicación. Pulsa 'Usar mi ubicación'.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, message = null) }

            // Comprimimos la foto antes de subirla; si falla, no se crea el reporte
            val photoBytes = current.photoUri?.let { uri ->
                mediaRepository.compressedJpeg(uri).getOrElse { error ->
                    _state.update {
                        it.copy(isSubmitting = false, message = "No se pudo procesar la foto: ${error.message}")
                    }
                    return@launch
                }
            }

            val report = IncidentReport(
                title = current.title.trim(),
                description = current.description.trim(),
                category = current.category,
                latitude = location.latitude,
                longitude = location.longitude,
                authorId = "" // El repositorio usa el usuario de la sesión (lo exige RLS)
            )

            createReport(report, photoBytes)
                .onSuccess {
                    // Limpiamos el formulario pero conservamos la ubicación
                    _state.value = ReportUiState(location = location, message = "Reporte creado correctamente")
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(isSubmitting = false, message = error.message ?: "No se pudo crear el reporte")
                    }
                }
        }
    }
}
