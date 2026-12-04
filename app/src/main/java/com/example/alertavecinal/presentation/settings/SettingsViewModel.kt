package com.example.alertavecinal.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.domain.usecase.UpdatePreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val radiusKm: Double = 5.0,
    val visibleCategories: Set<Category> = Category.entries.toSet(),
    val darkTheme: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observePreferences: ObserveUserPreferencesUseCase,
    private val updatePreferences: UpdatePreferencesUseCase
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val state: StateFlow<SettingsUiState> = combine(observePreferences(), message) { prefs, msg ->
        SettingsUiState(
            radiusKm = prefs.radiusKm,
            visibleCategories = prefs.visibleCategories,
            darkTheme = prefs.darkTheme,
            message = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onRadiusChanged(km: Double) {
        viewModelScope.launch {
            updatePreferences.setRadiusKm(km)
                .onSuccess { message.value = null }
                .onFailure { message.value = it.message }
        }
    }

    fun onCategoryToggled(category: Category, checked: Boolean) {
        viewModelScope.launch {
            val current = state.value.visibleCategories
            val updated = if (checked) current + category else current - category
            updatePreferences.setVisibleCategories(updated)
                .onSuccess { message.value = null }
                .onFailure { message.value = it.message }
        }
    }

    fun onDarkThemeChanged(enabled: Boolean) {
        viewModelScope.launch { updatePreferences.setDarkTheme(enabled) }
    }
}
