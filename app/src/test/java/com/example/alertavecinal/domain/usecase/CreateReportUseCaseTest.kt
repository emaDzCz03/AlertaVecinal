// test/.../CreateReportUseCaseTest.kt
package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.*
import com.example.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

private class FakeRepository : IncidentRepository {
    var createdCount = 0
    override fun observeNearby(latitude: Double, longitude: Double, radiusKm: Double): Flow<List<IncidentReport>> = emptyFlow()
    override suspend fun create(report: IncidentReport, photoBytes: ByteArray?): Result<String> {
        createdCount++
        return Result.success("id-1")
    }
    override suspend fun vote(reportId: String, userId: String): Result<Unit> = Result.success(Unit)
}

class CreateReportUseCaseTest {

    private val validReport = IncidentReport(
        title = "Bache en la calle 5",
        description = "Bache grande cerca de la esquina con la avenida",
        category = Category.BACHE,
        latitude = 17.0, longitude = -96.7, authorId = "user1"
    )

    @Test
    fun `rechaza título vacío sin llamar al repositorio`() = runTest {
        val repo = FakeRepository()
        val result = CreateReportUseCase(repo)(validReport.copy(title = " "), null)
        assertTrue(result.isFailure)
        assertEquals(0, repo.createdCount)
    }

    @Test
    fun `rechaza coordenadas fuera de rango`() = runTest {
        val result = CreateReportUseCase(FakeRepository())(validReport.copy(latitude = 120.0), null)
        assertTrue(result.isFailure)
    }

    @Test
    fun `crea el reporte cuando los datos son válidos`() = runTest {
        val repo = FakeRepository()
        val result = CreateReportUseCase(repo)(validReport, null)
        assertTrue(result.isSuccess)
        assertEquals(1, repo.createdCount)
    }
}