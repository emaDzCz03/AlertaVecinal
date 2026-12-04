// app/src/test/java/com/example/alertavecinal/domain/usecase/VoteReportUseCaseTest.kt
package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

private class FakeVoteRepository : IncidentRepository {
    val votes = mutableListOf<Pair<String, String>>()
    var voteResult: Result<Unit> = Result.success(Unit)

    override fun observeNearby(latitude: Double, longitude: Double, radiusKm: Double): Flow<List<IncidentReport>> =
        emptyFlow()

    override suspend fun create(report: IncidentReport, photoBytes: ByteArray?): Result<String> =
        Result.success("id-1")

    override suspend fun vote(reportId: String, userId: String): Result<Unit> {
        votes.add(reportId to userId)
        return voteResult
    }
}

class VoteReportUseCaseTest {

    @Test
    fun `rechaza reportId vacío sin llamar al repositorio`() = runTest {
        val repo = FakeVoteRepository()
        val result = VoteReportUseCase(repo)(" ", "user1")
        assertTrue(result.isFailure)
        assertTrue(repo.votes.isEmpty())
    }

    @Test
    fun `rechaza userId vacío sin llamar al repositorio`() = runTest {
        val repo = FakeVoteRepository()
        val result = VoteReportUseCase(repo)("report1", "")
        assertTrue(result.isFailure)
        assertTrue(repo.votes.isEmpty())
    }

    @Test
    fun `delega el voto al repositorio cuando los datos son válidos`() = runTest {
        val repo = FakeVoteRepository()
        val result = VoteReportUseCase(repo)("report1", "user1")
        assertTrue(result.isSuccess)
        assertEquals(listOf("report1" to "user1"), repo.votes)
    }

    @Test
    fun `propaga el error del repositorio si el usuario ya votó`() = runTest {
        val repo = FakeVoteRepository()
        repo.voteResult = Result.failure(IllegalStateException("Ya votaste en este reporte"))
        val result = VoteReportUseCase(repo)("report1", "user1")
        assertTrue(result.isFailure)
        assertEquals("Ya votaste en este reporte", result.exceptionOrNull()?.message)
    }
}
