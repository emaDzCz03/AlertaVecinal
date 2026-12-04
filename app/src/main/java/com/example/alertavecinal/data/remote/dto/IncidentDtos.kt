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

// Datos para crear un reporte. El id lo genera la app para no depender de la respuesta del servidor.
@Serializable
data class NewIncidentDto(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("photo_url") val photoUrl: String?,
    @SerialName("author_id") val authorId: String
)

// Voto de un usuario sobre un reporte (la clave compuesta impide votar dos veces)
@Serializable
data class VoteDto(
    @SerialName("report_id") val reportId: String,
    @SerialName("user_id") val userId: String
)

// Parámetros de la función SQL nearby_incidents(lat, lng, radius_km)
@Serializable
data class NearbyParamsDto(
    val lat: Double,
    val lng: Double,
    @SerialName("radius_km") val radiusKm: Double
)
