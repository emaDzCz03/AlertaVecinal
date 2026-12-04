package com.example.alertavecinal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.alertavecinal.data.local.entity.PendingReportEntity

@Dao
interface PendingReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PendingReportEntity)

    @Query("SELECT * FROM pending_reports ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingReportEntity>

    @Query("DELETE FROM pending_reports WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT COUNT(*) FROM pending_reports")
    suspend fun count(): Int
}
