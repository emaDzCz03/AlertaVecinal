package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.GeoLocation

// Contrato de ubicación. La implementación con LocationManager vive en data.
interface LocationRepository {
    suspend fun currentLocation(): Result<GeoLocation>
}
