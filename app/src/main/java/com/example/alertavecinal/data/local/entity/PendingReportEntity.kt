package com.example.alertavecinal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Reporte creado sin conexión, esperando para enviarse
@Entity(tableName = "pending_reports")
data class PendingReportEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val photoBytes: ByteArray?,
    val createdAt: Long
)
