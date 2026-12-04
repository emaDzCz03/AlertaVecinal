package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserPreferencesUseCase(private val repository: PreferencesRepository) {
    operator fun invoke(): Flow<UserPreferences> = repository.observe()
}
