package com.example.alertavecinal.di

import android.content.Context
import androidx.room.Room
import com.example.alertavecinal.data.local.AlertaVecinalDatabase
import com.example.alertavecinal.data.local.dao.IncidentDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Base de datos local (caché de reportes). Se crea una sola vez para toda la app.
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AlertaVecinalDatabase =
        Room.databaseBuilder(context, AlertaVecinalDatabase::class.java, "alertavecinal.db").build()

    @Provides
    fun provideIncidentDao(database: AlertaVecinalDatabase): IncidentDao = database.incidentDao()
}
