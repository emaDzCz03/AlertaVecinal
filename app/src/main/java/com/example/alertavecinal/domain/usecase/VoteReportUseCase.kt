package com.example.alertavecinal.domain.usecase

// domain/usecase/VoteReportUseCase.kt

import com.example.alertavecinal.domain.repository.IncidentRepository

class VoteReportUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(reportId: String, userId: String): Result<Unit> {
        if (reportId.isBlank() || userId.isBlank()) return Result.failure(IllegalArgumentException("Datos incompletos"))
        return repository.vote(reportId, userId)
    }
}