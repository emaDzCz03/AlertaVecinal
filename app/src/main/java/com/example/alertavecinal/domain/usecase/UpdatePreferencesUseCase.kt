package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.repository.PreferencesRepository

class UpdatePreferencesUseCase(private val repository: PreferencesRepository) {

    suspend fun setRadiusKm(km: Double): Result<Unit> {
        if (km !in MIN_RADIUS_KM..MAX_RADIUS_KM) {
            return Result.failure(IllegalArgumentException("El radio debe estar entre 1 y 20 km"))
        }
        repository.setRadiusKm(km)
        return Result.success(Unit)
    }

    suspend fun setVisibleCategories(categories: Set<Category>): Result<Unit> {
        if (categories.isEmpty()) {
            return Result.failure(IllegalArgumentException("Selecciona al menos una categoría"))
        }
        repository.setVisibleCategories(categories)
        return Result.success(Unit)
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        repository.setDarkTheme(enabled)
    }

    companion object {
        const val MIN_RADIUS_KM = 1.0
        const val MAX_RADIUS_KM = 20.0
    }
}
