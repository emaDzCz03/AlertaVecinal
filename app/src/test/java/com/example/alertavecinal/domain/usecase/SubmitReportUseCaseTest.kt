package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.SubmitOutcome
import com.example.alertavecinal.domain.repository.ConnectivityChecker
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.ReportOutbox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeIncidentGateway(
    var createResult: Result<String> = Result.success("id-1")
) : IncidentRepository {
    var createCalls = 0
    override fun observeNearby(latitude: Double, longitude: Double, radiusKm: Double): Flow<List<IncidentReport>> =
        emptyFlow()
    override suspend fun create(report: IncidentReport, photoBytes: ByteArray?): Result<String> {
        createCalls++
        return createResult
    }
    override suspend fun vote(reportId: String, userId: String): Result<Unit> = Result.success(Unit)
}

private class FakeOutboxGateway : ReportOutbox {
    val saved = mutableListOf<IncidentReport>()
    override suspend fun save(report: IncidentReport, photoBytes: ByteArray?): Result<Unit> {
        saved.add(report)
        return Result.success(Unit)
    }
    override suspend fun count(): Int = saved.size
    override suspend fun drain(send: suspend (IncidentReport, ByteArray?) -> Result<String>): Int {
        var sent = 0
        for (report in saved.toList()) {
            if (send(report, null).isSuccess) {
                saved.remove(report)
                sent++
            }
        }
        return sent
    }
}

private class FakeConnectivityGateway(var online: Boolean) : ConnectivityChecker {
    override fun isOnline(): Boolean = online
}

private val validReport = IncidentReport(
    title = "Bache",
    description = "Bache grande cerca de la escuela",
    category = Category.BACHE,
    latitude = 17.0,
    longitude = -96.7,
    authorId = ""
)

class SubmitReportUseCaseTest {

    @Test
    fun `sin conexion guarda el reporte en la cola sin intentar enviarlo`() = runTest {
        val gateway = FakeIncidentGateway()
        val outbox = FakeOutboxGateway()
        val useCase = SubmitReportUseCase(
            CreateReportUseCase(gateway), outbox, FakeConnectivityGateway(online = false)
        )

        val result = useCase(validReport, null)

        assertEquals(SubmitOutcome.Queued, result.getOrNull())
        assertEquals(1, outbox.saved.size)
        assertEquals(0, gateway.createCalls)
    }

    @Test
    fun `con conexion envia el reporte y devuelve su id`() = runTest {
        val gateway = FakeIncidentGateway(Result.success("abc"))
        val outbox = FakeOutboxGateway()
        val useCase = SubmitReportUseCase(
            CreateReportUseCase(gateway), outbox, FakeConnectivityGateway(online = true)
        )

        assertEquals(SubmitOutcome.Sent("abc"), useCase(validReport, null).getOrNull())
        assertTrue(outbox.saved.isEmpty())
    }

    @Test
    fun `si el envio falla por red el reporte se guarda en la cola`() = runTest {
        val gateway = FakeIncidentGateway(Result.failure(IllegalStateException("timeout de red")))
        val outbox = FakeOutboxGateway()
        val useCase = SubmitReportUseCase(
            CreateReportUseCase(gateway), outbox, FakeConnectivityGateway(online = true)
        )

        assertEquals(SubmitOutcome.Queued, useCase(validReport, null).getOrNull())
        assertEquals(1, outbox.saved.size)
    }

    @Test
    fun `un reporte invalido no se guarda ni se envia`() = runTest {
        val gateway = FakeIncidentGateway()
        val outbox = FakeOutboxGateway()
        val useCase = SubmitReportUseCase(
            CreateReportUseCase(gateway), outbox, FakeConnectivityGateway(online = false)
        )

        val result = useCase(validReport.copy(title = " "), null)

        assertTrue(result.isFailure)
        assertTrue(outbox.saved.isEmpty())
        assertEquals(0, gateway.createCalls)
    }

    @Test
    fun `sincronizar sin conexion no envia nada`() = runTest {
        val gateway = FakeIncidentGateway()
        val outbox = FakeOutboxGateway()
        outbox.save(validReport, null)
        val sync = SyncPendingReportsUseCase(
            CreateReportUseCase(gateway), outbox, FakeConnectivityGateway(online = false)
        )

        assertEquals(0, sync())
        assertEquals(1, sync.pendingCount())
        assertEquals(0, gateway.createCalls)
    }

    @Test
    fun `sincronizar con conexion envia los pendientes y los borra de la cola`() = runTest {
        val gateway = FakeIncidentGateway()
        val outbox = FakeOutboxGateway()
        outbox.save(validReport, null)
        outbox.save(validReport, null)
        val sync = SyncPendingReportsUseCase(
            CreateReportUseCase(gateway), outbox, FakeConnectivityGateway(online = true)
        )

        assertEquals(2, sync())
        assertEquals(0, sync.pendingCount())
    }
}
