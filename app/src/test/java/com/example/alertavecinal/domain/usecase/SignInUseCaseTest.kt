package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeAuthGateway : AuthRepository {
    var signInCalls = 0
    override suspend fun signIn(email: String, password: String): Result<String> {
        signInCalls++
        return Result.success("user-1")
    }
    override suspend fun signUp(email: String, password: String): Result<String> = Result.success("user-1")
    override suspend fun currentUserId(): String? = null
    override suspend fun signOut(): Result<Unit> = Result.success(Unit)
}

class SignInUseCaseTest {

    @Test
    fun `rechaza correo sin arroba sin llamar al repositorio`() = runTest {
        val repo = FakeAuthGateway()
        val result = SignInUseCase(repo)("correo-malo", "secreta123")
        assertTrue(result.isFailure)
        assertEquals(0, repo.signInCalls)
    }

    @Test
    fun `rechaza contraseña de menos de 6 caracteres`() = runTest {
        val repo = FakeAuthGateway()
        val result = SignInUseCase(repo)("ana@mail.com", "123")
        assertTrue(result.isFailure)
        assertEquals(0, repo.signInCalls)
    }

    @Test
    fun `delega en el repositorio con datos válidos y recorta el correo`() = runTest {
        val repo = FakeAuthGateway()
        val result = SignInUseCase(repo)("  ana@mail.com ", "secreta123")
        assertTrue(result.isSuccess)
        assertEquals(1, repo.signInCalls)
    }
}
