package com.example.alertavecinal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.alertavecinal.data.local.dao.IncidentDao
import com.example.alertavecinal.data.local.entity.IncidentEntity

@Database(entities = [IncidentEntity::class], version = 1, exportSchema = false)
abstract class AlertaVecinalDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
}
