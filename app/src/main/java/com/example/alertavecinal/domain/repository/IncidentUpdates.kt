package com.example.alertavecinal.domain.repository

import kotlinx.coroutines.flow.Flow

// Avisa cuando cambian reportes o votos en la nube. La implementación con Realtime vive en data.
interface IncidentUpdates {
    fun changes(): Flow<Unit>
}
