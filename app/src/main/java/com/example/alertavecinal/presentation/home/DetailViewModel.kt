package com.example.alertavecinal.presentation.home

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.repository.PhotoLoader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DetailUiState(
    val photo: ImageBitmap? = null,
    val isLoadingPhoto: Boolean = false,
    val photoError: String? = null
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val photoLoader: PhotoLoader
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    // Descarga y muestra la foto una sola vez por reporte
    fun loadPhoto(url: String?) {
        if (url == null || _state.value.photo != null || _state.value.isLoadingPhoto) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingPhoto = true, photoError = null) }
            photoLoader.download(url)
                .onSuccess { bytes ->
                    val bitmap = withContext(Dispatchers.Default) {
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    }
                    if (bitmap == null) {
                        _state.update { it.copy(isLoadingPhoto = false, photoError = "No se pudo mostrar la foto") }
                    } else {
                        _state.update { it.copy(photo = bitmap.asImageBitmap(), isLoadingPhoto = false) }
                    }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoadingPhoto = false, photoError = error.message) }
                }
        }
    }
}
