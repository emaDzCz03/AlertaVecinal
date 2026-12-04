package com.example.alertavecinal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.alertavecinal.data.local.dao.IncidentDao
import com.example.alertavecinal.data.local.dao.PendingReportDao
import com.example.alertavecinal.data.local.entity.IncidentEntity
import com.example.alertavecinal.data.local.entity.PendingReportEntity

@Database(
    entities = [IncidentEntity::class, PendingReportEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AlertaVecinalDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
    abstract fun pendingReportDao(): PendingReportDao
}
