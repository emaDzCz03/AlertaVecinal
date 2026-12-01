package com.example.alertavecinal.domain.model

data class IncidentReport(
    val id: String = "",
    val title: String,
    val description: String,
    val category: Category,
    val status: IncidentStatus = IncidentStatus.PENDIENTE,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null,
    val authorId: String,
    val votes: Int = 0,
    val createdAt: Long = 0L
)