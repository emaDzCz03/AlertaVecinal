package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.repository.LocationRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeLocationGateway(
    private val result: Result<GeoLocation>
) : LocationRepository {
    override suspend fun currentLocation(): Result<GeoLocation> = result
}

class GetCurrentLocationUseCaseTest {

    @Test
    fun `devuelve la ubicación que entrega el repositorio`() = runTest {
        val expected = GeoLocation(17.07, -96.72)
        val useCase = GetCurrentLocationUseCase(FakeLocationGateway(Result.success(expected)))
        assertEquals(expected, useCase().getOrNull())
    }

    @Test
    fun `propaga el error cuando no hay ubicación`() = runTest {
        val useCase = GetCurrentLocationUseCase(
            FakeLocationGateway(Result.failure(IllegalStateException("GPS apagado")))
        )
        assertTrue(useCase().isFailure)
    }
}
