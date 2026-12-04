package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

// Contrato de preferencias del usuario. La implementación vive en data (DataStore).
interface PreferencesRepository {
    fun observe(): Flow<UserPreferences>
    suspend fun setRadiusKm(km: Double)
    suspend fun setVisibleCategories(categories: Set<Category>)
    suspend fun setDarkTheme(enabled: Boolean)
}
