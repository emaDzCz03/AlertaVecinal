package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.IncidentUpdates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce

class ObserveIncidentChangesUseCase(private val updates: IncidentUpdates) {

    // Agrupa ráfagas de cambios. Si Realtime no conecta, no emite nada y queda el refresco de 30 segundos.
    operator fun invoke(): Flow<Unit> =
        updates.changes()
            .debounce(DEBOUNCE_MS)
            .catch { /* sin tiempo real: la pantalla sigue con su refresco periódico */ }

    private companion object {
        const val DEBOUNCE_MS = 300L
    }
}
