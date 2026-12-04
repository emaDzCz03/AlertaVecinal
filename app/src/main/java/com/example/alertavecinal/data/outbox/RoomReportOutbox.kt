package com.example.alertavecinal.data.outbox

import com.example.alertavecinal.data.local.dao.PendingReportDao
import com.example.alertavecinal.data.local.entity.PendingReportEntity
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.ReportOutbox
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomReportOutbox @Inject constructor(
    private val dao: PendingReportDao
) : ReportOutbox {

    override suspend fun save(report: IncidentReport, photoBytes: ByteArray?): Result<Unit> = runCatching {
        dao.insert(
            PendingReportEntity(
                id = UUID.randomUUID().toString(),
                title = report.title,
                description = report.description,
                category = report.category.name,
                latitude = report.latitude,
                longitude = report.longitude,
                photoBytes = photoBytes,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun count(): Int = dao.count()

    override suspend fun drain(send: suspend (IncidentReport, ByteArray?) -> Result<String>): Int {
        var sent = 0
        for (item in dao.getAll()) {
            val report = IncidentReport(
                title = item.title,
                description = item.description,
                category = Category.valueOf(item.category),
                latitude = item.latitude,
                longitude = item.longitude,
                authorId = ""
            )
            if (send(report, item.photoBytes).isSuccess) {
                dao.delete(item.id)
                sent++
            }
        }
        return sent
    }
}
