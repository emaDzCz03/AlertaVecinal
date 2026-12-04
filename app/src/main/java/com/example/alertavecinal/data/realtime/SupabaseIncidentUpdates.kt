package com.example.alertavecinal.data.realtime

import com.example.alertavecinal.domain.repository.IncidentUpdates
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge

@Singleton
class SupabaseIncidentUpdates @Inject constructor(
    private val supabase: SupabaseClient
) : IncidentUpdates {

    // Escucha inserciones, actualizaciones y borrados de reportes y votos.
    // Cada evento emite un aviso; los ViewModels vuelven a consultar la lista.
    override fun changes(): Flow<Unit> = flow {
        val channel = supabase.channel("live-${System.nanoTime()}")
        val reports = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "incident_reports"
        }
        val votes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "incident_votes"
        }
        channel.subscribe()
        merge(reports, votes).collect { emit(Unit) }
    }
}
