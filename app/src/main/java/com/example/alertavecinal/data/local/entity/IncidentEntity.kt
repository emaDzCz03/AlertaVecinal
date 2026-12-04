package com.example.alertavecinal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Fila de la caché local de reportes (Room). Refleja la tabla remota pero sin lógica.
@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String?,
    val authorId: String,
    val votes: Int,
    val createdAt: Long
)
