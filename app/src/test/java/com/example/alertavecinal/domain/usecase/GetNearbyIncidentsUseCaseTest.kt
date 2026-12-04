// app/src/test/java/com/example/alertavecinal/domain/usecase/GetNearbyIncidentsUseCaseTest.kt
package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakeNearbyRepository(private val reports: List<IncidentReport>) : IncidentRepository {
    var lastLatitude: Double? = null
    var lastLongitude: Double? = null
    var lastRadiusKm: Double? = null

    override fun observeNearby(latitude: Double, longitude: Double, radiusKm: Double): Flow<List<IncidentReport>> {
        lastLatitude = latitude
        lastLongitude = longitude
        lastRadiusKm = radiusKm
        return flowOf(reports)
    }

    override suspend fun create(report: IncidentReport, photoBytes: ByteArray?): Result<String> =
        Result.success("id-1")

    override suspend fun vote(reportId: String, userId: String): Result<Unit> = Result.success(Unit)
}

private fun report(category: Category) = IncidentReport(
    title = "Reporte",
    description = "Descripción de prueba",
    category = category,
    latitude = 17.0,
    longitude = -96.7,
    authorId = "user1"
)

class GetNearbyIncidentsUseCaseTest {

    private val reports = listOf(
        report(Category.BACHE),
        report(Category.ALUMBRADO),
        report(Category.BASURA)
    )

    @Test
    fun `filtra los reportes por categorías visibles`() = runTest {
        val useCase = GetNearbyIncidentsUseCase(FakeNearbyRepository(reports))
        val result = useCase(17.0, -96.7, 5.0, setOf(Category.BACHE, Category.BASURA)).first()
        assertEquals(listOf(Category.BACHE, Category.BASURA), result.map { it.category })
    }

    @Test
    fun `devuelve todos los reportes si todas las categorías son visibles`() = runTest {
        val useCase = GetNearbyIncidentsUseCase(FakeNearbyRepository(reports))
        val result = useCase(17.0, -96.7, 5.0, Category.entries.toSet()).first()
        assertEquals(reports.size, result.size)
    }

    @Test
    fun `devuelve lista vacía si no hay categorías visibles`() = runTest {
        val useCase = GetNearbyIncidentsUseCase(FakeNearbyRepository(reports))
        val result = useCase(17.0, -96.7, 5.0, emptySet()).first()
        assertEquals(emptyList<IncidentReport>(), result)
    }

    @Test
    fun `pasa latitud, longitud y radio al repositorio`() = runTest {
        val repo = FakeNearbyRepository(reports)
        GetNearbyIncidentsUseCase(repo)(17.05, -96.72, 3.5, setOf(Category.BACHE)).first()
        assertEquals(17.05, repo.lastLatitude!!, 0.0)
        assertEquals(-96.72, repo.lastLongitude!!, 0.0)
        assertEquals(3.5, repo.lastRadiusKm!!, 0.0)
    }
}
