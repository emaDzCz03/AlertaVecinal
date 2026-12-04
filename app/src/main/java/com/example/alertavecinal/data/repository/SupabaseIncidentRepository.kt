package com.example.alertavecinal.data.repository

import com.example.alertavecinal.data.local.dao.IncidentDao
import com.example.alertavecinal.data.mapper.toDomain
import com.example.alertavecinal.data.mapper.toEntity
import com.example.alertavecinal.data.mapper.toInsertDto
import com.example.alertavecinal.data.remote.dto.IncidentReportDto
import com.example.alertavecinal.data.remote.dto.NearbyParamsDto
import com.example.alertavecinal.data.remote.dto.VoteDto
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.util.GeoUtils
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

private const val PHOTO_BUCKET = "incident-photos"

@Singleton
class SupabaseIncidentRepository @Inject constructor(
    private val supabase: SupabaseClient,
    private val dao: IncidentDao
) : IncidentRepository {

    // Primero emite la caché local (funciona sin conexión), luego actualiza desde la nube.
    override fun observeNearby(
        latitude: Double,
        longitude: Double,
        radiusKm: Double
    ): Flow<List<IncidentReport>> = flow {
        val cached = dao.getAll()
            .map { it.toDomain() }
            .filter { GeoUtils.distanceKm(latitude, longitude, it.latitude, it.longitude) <= radiusKm }
        if (cached.isNotEmpty()) emit(cached)

        try {
            val fresh = supabase.postgrest
                .rpc("nearby_incidents", NearbyParamsDto(latitude, longitude, radiusKm))
                .decodeList<IncidentReportDto>()
                .map { it.toDomain() }
            dao.upsertAll(fresh.map { it.toEntity() })
            emit(fresh)
        } catch (e: Exception) {
            // Sin conexión: nos quedamos con la caché. Si tampoco hay caché, el error llega a la UI.
            if (cached.isEmpty()) throw e
        }
    }

    override suspend fun create(report: IncidentReport, photoBytes: ByteArray?): Result<String> =
        runCatching {
            val userId = supabase.auth.currentUserOrNull()?.id
                ?: error("Debes iniciar sesión para crear un reporte")
            val reportId = UUID.randomUUID().toString()
            val photoUrl = photoBytes?.let { uploadPhoto(userId, it) }

            supabase.postgrest
                .from("incident_reports")
                .insert(report.toInsertDto(reportId, userId, photoUrl))

            reportId
        }

    override suspend fun vote(reportId: String, userId: String): Result<Unit> =
        runCatching {
            supabase.postgrest
                .from("incident_votes")
                .insert(VoteDto(reportId = reportId, userId = userId))
            Unit
        }.recoverCatching { error ->
            throw IllegalStateException(friendlyVoteError(error.message))
        }

    private fun friendlyVoteError(raw: String?): String = when {
        raw == null -> "No se pudo registrar el voto"
        raw.contains("duplicate key", ignoreCase = true) -> "Ya votaste en este reporte"
        raw.contains("row-level security", ignoreCase = true) -> "No puedes votar tu propio reporte"
        else -> raw
    }

    private suspend fun uploadPhoto(userId: String, bytes: ByteArray): String {
        val path = "$userId/${UUID.randomUUID()}.jpg"
        val bucket = supabase.storage.from(PHOTO_BUCKET)
        bucket.upload(path, bytes) {
            upsert = false
            contentType = ContentType.Image.JPEG
        }
        return bucket.publicUrl(path)
    }
}
