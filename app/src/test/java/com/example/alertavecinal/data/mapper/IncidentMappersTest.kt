package com.example.alertavecinal.data.mapper

import com.example.alertavecinal.data.remote.dto.IncidentReportDto
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IncidentMappersTest {

    private val dto = IncidentReportDto(
        id = "abc-123",
        title = "Bache",
        description = "Bache grande en la esquina",
        category = "BACHE",
        status = "EN_REVISION",
        latitude = 17.0,
        longitude = -96.7,
        photoUrl = "https://x.supabase.co/storage/v1/object/public/incident-photos/u/f.jpg",
        authorId = "user-1",
        votes = 4,
        createdAt = "2026-12-03T10:00:00.123456+00:00"
    )

    @Test
    fun `convierte el DTO a dominio con enums y campos correctos`() {
        val report = dto.toDomain()
        assertEquals("abc-123", report.id)
        assertEquals(Category.BACHE, report.category)
        assertEquals(IncidentStatus.EN_REVISION, report.status)
        assertEquals(4, report.votes)
        assertEquals(dto.photoUrl, report.photoUrl)
    }

    @Test
    fun `interpreta created_at como UTC en milisegundos`() {
        val expected = Instant.parse("2026-12-03T10:00:00Z").toEpochMilli()
        assertEquals(expected, dto.toDomain().createdAt)
    }

    @Test
    fun `usa valores por defecto si faltan id y created_at`() {
        val report = dto.copy(id = null, createdAt = null).toDomain()
        assertEquals("", report.id)
        assertEquals(0L, report.createdAt)
    }

    @Test
    fun `el insert usa el id, autor y foto recibidos`() {
        val domain = IncidentReport(
            title = "Luz",
            description = "Poste sin luz desde ayer",
            category = Category.ALUMBRADO,
            latitude = 17.1,
            longitude = -96.8,
            authorId = "ignorado"
        )
        val insert = domain.toInsertDto(id = "report-7", authorId = "user-9", photoUrl = null)
        assertEquals("report-7", insert.id)
        assertEquals("ALUMBRADO", insert.category)
        assertEquals("user-9", insert.authorId)
        assertNull(insert.photoUrl)
    }
}
