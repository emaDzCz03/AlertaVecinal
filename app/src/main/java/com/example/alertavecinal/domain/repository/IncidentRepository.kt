package com.example.alertavecinal.domain.model.repository

import com.example.alertavecinal.domain.model.IncidentReport
import kotlinx.coroutines.flow.Flow

interface IncidentRepository {
    fun observeNearby(latitude: Double, longitude: Double, radiusKm: Double): Flow<List<IncidentReport>>
    suspend fun create(report: IncidentReport, photoBytes: ByteArray?): Result<String>
    suspend fun vote(reportId: String, userId: String): Result<Unit>
}