package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.repository.LocationRepository

class GetCurrentLocationUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(): Result<GeoLocation> = repository.currentLocation()
}
