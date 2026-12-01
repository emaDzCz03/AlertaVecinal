package com.example.alertavecinal.domain.usecase


import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetNearbyIncidentsUseCase(private val repository: IncidentRepository) {

    operator fun invoke(
        latitude: Double,
        longitude: Double,
        radiusKm: Double,
        visibleCategories: Set<Category>
    ): Flow<List<IncidentReport>> =
        repository.observeNearby(latitude, longitude, radiusKm).map { list ->
            list.filter { it.category in visibleCategories }
        }
}