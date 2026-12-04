package com.example.alertavecinal.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Fila de la tabla incident_reports tal como la devuelve Supabase
@Serializable
data class IncidentReportDto(
    val id: String? = null,
    val title: String,
    val description: String,
    val category: String,
    val status: String = "PENDIENTE",
    val latitude: Double,
    val longitude: Double,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("author_id") val authorId: String,
    val votes: Int = 0,
    @SerialName("created_at") val createdAt: String? = null
)

// Datos que enviamos al crear un reporte (el id, estado y votos los pone la base)
@Serializable
data class NewIncidentDto(
    val title: String,
    val description: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("photo_url") val photoUrl: String?,
    @SerialName("author_id") val authorId: String
)

// Parámetros de la función SQL nearby_incidents(lat, lng, radius_km)
@Serializable
data class NearbyParamsDto(
    val lat: Double,
    val lng: Double,
    @SerialName("radius_km") val radiusKm: Double
)
