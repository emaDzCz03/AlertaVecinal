package com.example.alertavecinal.domain.model

// Resultado de enviar un reporte: se subió al momento o quedó guardado para enviarlo después.
sealed interface SubmitOutcome {
    data class Sent(val reportId: String) : SubmitOutcome
    data object Queued : SubmitOutcome
}
