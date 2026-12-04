package com.example.alertavecinal.data.mapper

import com.example.alertavecinal.data.remote.dto.IncidentReportDto
import com.example.alertavecinal.data.remote.dto.NewIncidentDto
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// Supabase devuelve timestamps como "2026-12-03T10:00:00.123+00:00".
// Tomamos los primeros 19 caracteres y los leemos como UTC.
// Evitamos java.time porque en Android requiere API 26 y el minSdk del proyecto es 24.
internal fun parseTimestamp(value: String?): Long {
    if (value == null) return 0L
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(value.take(19))?.time ?: 0L
    }.getOrDefault(0L)
}

fun IncidentReportDto.toDomain(): IncidentReport = IncidentReport(
    id = id ?: "",
    title = title,
    description = description,
    category = Category.valueOf(category),
    status = IncidentStatus.valueOf(status),
    latitude = latitude,
    longitude = longitude,
    photoUrl = photoUrl,
    authorId = authorId,
    votes = votes,
    createdAt = parseTimestamp(createdAt)
)

fun IncidentReport.toInsertDto(id: String, authorId: String, photoUrl: String?): NewIncidentDto =
    NewIncidentDto(
        id = id,
        title = title,
        description = description,
        category = category.name,
        latitude = latitude,
        longitude = longitude,
        photoUrl = photoUrl,
        authorId = authorId
    )
