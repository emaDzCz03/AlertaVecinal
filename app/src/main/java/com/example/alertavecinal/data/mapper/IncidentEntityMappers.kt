package com.example.alertavecinal.data.mapper

import com.example.alertavecinal.data.local.entity.IncidentEntity
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus

fun IncidentEntity.toDomain(): IncidentReport = IncidentReport(
    id = id,
    title = title,
    description = description,
    category = Category.valueOf(category),
    status = IncidentStatus.valueOf(status),
    latitude = latitude,
    longitude = longitude,
    photoUrl = photoUrl,
    authorId = authorId,
    votes = votes,
    createdAt = createdAt
)

fun IncidentReport.toEntity(): IncidentEntity = IncidentEntity(
    id = id,
    title = title,
    description = description,
    category = category.name,
    status = status.name,
    latitude = latitude,
    longitude = longitude,
    photoUrl = photoUrl,
    authorId = authorId,
    votes = votes,
    createdAt = createdAt
)
