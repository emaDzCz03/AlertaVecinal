package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.SubmitOutcome
import com.example.alertavecinal.domain.repository.ConnectivityChecker
import com.example.alertavecinal.domain.repository.ReportOutbox

// Envía un reporte si hay conexión; si no, o si el envío falla, lo guarda en la cola.
class SubmitReportUseCase(
    private val createReport: CreateReportUseCase,
    private val outbox: ReportOutbox,
    private val connectivity: ConnectivityChecker
) {
    suspend operator fun invoke(report: IncidentReport, photoBytes: ByteArray?): Result<SubmitOutcome> {
        // Los datos inválidos no se guardan: nunca llegarían a enviarse bien
        ReportRules.validate(report).onFailure { return Result.failure(it) }

        if (!connectivity.isOnline()) return queue(report, photoBytes)

        val sent = createReport(report, photoBytes)
        if (sent.isSuccess) {
            return Result.success(SubmitOutcome.Sent(sent.getOrThrow()))
        }
        // Error de red o del servidor: lo guardamos para enviarlo después
        return queue(report, photoBytes)
    }

    private suspend fun queue(report: IncidentReport, photoBytes: ByteArray?): Result<SubmitOutcome> {
        val saved = outbox.save(report, photoBytes)
        return if (saved.isSuccess) Result.success(SubmitOutcome.Queued) else Result.failure(saved.exceptionOrNull()!!)
    }
}