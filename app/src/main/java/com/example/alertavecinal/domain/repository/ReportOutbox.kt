package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.IncidentReport

// Cola de reportes pendientes de enviar. La implementación con Room vive en data.
interface ReportOutbox {
    suspend fun save(report: IncidentReport, photoBytes: ByteArray?): Result<Unit>
    suspend fun count(): Int

    // Intenta enviar cada pendiente con la función dada. Borra los enviados y devuelve cuántos se enviaron.
    suspend fun drain(send: suspend (IncidentReport, ByteArray?) -> Result<String>): Int
}
