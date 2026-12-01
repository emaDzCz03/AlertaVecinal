package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository

class CreateReportUseCase(private val repository: IncidentRepository) {

    suspend operator fun invoke(report: IncidentReport, photoBytes: ByteArray?): Result<String> {
        if (report.title.isBlank()) return Result.failure(IllegalArgumentException("El título es obligatorio"))
        if (report.description.length < 10) return Result.failure(IllegalArgumentException("La descripción es muy corta"))
        if (report.latitude !in -90.0..90.0 || report.longitude !in -180.0..180.0)
            return Result.failure(IllegalArgumentException("Coordenadas inválidas"))
        return repository.create(report, photoBytes)
    }
}