package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentReport

// Reglas de validación de un reporte. Se usan antes de guardarlo o enviarlo.
internal object ReportRules {
    fun validate(report: IncidentReport): Result<Unit> = when {
        report.title.isBlank() -> Result.failure(IllegalArgumentException("El título es obligatorio"))
        report.description.length < 10 -> Result.failure(IllegalArgumentException("La descripción es muy corta"))
        report.latitude !in -90.0..90.0 || report.longitude !in -180.0..180.0 ->
            Result.failure(IllegalArgumentException("Coordenadas inválidas"))
        else -> Result.success(Unit)
    }
}
