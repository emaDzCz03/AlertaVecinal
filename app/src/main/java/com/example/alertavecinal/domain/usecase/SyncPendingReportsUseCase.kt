package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.ConnectivityChecker
import com.example.alertavecinal.domain.repository.ReportOutbox

// Envía los reportes guardados sin conexión cuando vuelve internet.
class SyncPendingReportsUseCase(
    private val createReport: CreateReportUseCase,
    private val outbox: ReportOutbox,
    private val connectivity: ConnectivityChecker
) {
    suspend fun pendingCount(): Int = outbox.count()

    // Devuelve cuántos pendientes se enviaron. Sin conexión no intenta nada.
    suspend operator fun invoke(): Int {
        if (!connectivity.isOnline()) return 0
        return outbox.drain { report, photoBytes -> createReport(report, photoBytes) }
    }
}
