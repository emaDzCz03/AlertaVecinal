package com.example.alertavecinal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.alertavecinal.data.local.entity.IncidentEntity

@Dao
interface IncidentDao {

    @Query("SELECT * FROM incidents")
    suspend fun getAll(): List<IncidentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<IncidentEntity>)
}
