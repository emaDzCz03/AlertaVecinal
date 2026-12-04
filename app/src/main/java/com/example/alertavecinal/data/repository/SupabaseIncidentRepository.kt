package com.example.alertavecinal.data.repository

import com.example.alertavecinal.data.mapper.toDomain
import com.example.alertavecinal.data.mapper.toInsertDto
import com.example.alertavecinal.data.remote.dto.IncidentReportDto
import com.example.alertavecinal.data.remote.dto.NearbyParamsDto
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val PHOTO_BUCKET = "incident-photos"

@Singleton
class SupabaseIncidentRepository @Inject constructor(
    private val supabase: SupabaseClient
) : IncidentRepository {

    // Lectura de reportes cercanos mediante la función SQL nearby_incidents.
    // Es una consulta única; la escucha en tiempo real se agrega en el bloque de voto y estado.
    override fun observeNearby(
        latitude: Double,
        longitude: Double,
        radiusKm: Double
    ): Flow<List<IncidentReport>> = flow {
        val rows = supabase.postgrest
            .rpc("nearby_incidents", NearbyParamsDto(latitude, longitude, radiusKm))
            .decodeList<IncidentReportDto>()
        emit(rows.map { it.toDomain() })
    }

    // Crea el reporte: primero sube la foto (si existe) y luego inserta la fila.
    // El autor siempre es el usuario autenticado, porque la política RLS lo exige.
    override suspend fun create(report: IncidentReport, photoBytes: ByteArray?): Result<String> =
        runCatching {
            val userId = supabase.auth.currentUserOrNull()?.id
                ?: error("Debes iniciar sesión para crear un reporte")
            val photoUrl = photoBytes?.let { uploadPhoto(userId, it) }

            val inserted = supabase.postgrest
                .from("incident_reports")
                .insert(report.toInsertDto(userId, photoUrl))
                .decodeSingle<IncidentReportDto>()

            inserted.id ?: error("La base de datos no devolvió el id del reporte")
        }

    // Pendiente: se implementa en el siguiente bloque (voto y estado)
    override suspend fun vote(reportId: String, userId: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("El voto se implementa en el siguiente bloque"))

    // Ruta: {userId}/{uuid}.jpg, así la política de Storage deja subir solo a la carpeta propia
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
