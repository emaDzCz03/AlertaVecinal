package com.example.alertavecinal.presentation.auth

import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.usecase.SignInUseCase
import com.example.alertavecinal.domain.usecase.SignUpUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private class FakeAuthRepository(
    private val result: Result<String> = Result.success("user-1")
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<String> = result
    override suspend fun signUp(email: String, password: String): Result<String> = result
    override suspend fun currentUserId(): String? = null
    override suspend fun signOut(): Result<Unit> = Result.success(Unit)
}

class LoginViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(repo: AuthRepository = FakeAuthRepository()) = LoginViewModel(
        signIn = SignInUseCase(repo),
        signUp = SignUpUseCase(repo),
        authRepository = repo
    )

    @Test
    fun `inicia sesión con credenciales válidas`() {
        val vm = viewModel()
        vm.onEvent(LoginUiEvent.EmailChanged("ana@mail.com"))
        vm.onEvent(LoginUiEvent.PasswordChanged("secreta123"))
        vm.onEvent(LoginUiEvent.SignInClicked)

        assertEquals("user-1", vm.state.value.signedInUserId)
        assertNull(vm.state.value.errorMessage)
    }

    @Test
    fun `muestra error de validación si el correo no es válido`() {
        val vm = viewModel()
        vm.onEvent(LoginUiEvent.EmailChanged("sin-arroba"))
        vm.onEvent(LoginUiEvent.PasswordChanged("secreta123"))
        vm.onEvent(LoginUiEvent.SignInClicked)

        assertNull(vm.state.value.signedInUserId)
        assertEquals("Correo inválido", vm.state.value.errorMessage)
    }

    @Test
    fun `muestra el error del repositorio cuando las credenciales fallan`() {
        val vm = viewModel(FakeAuthRepository(Result.failure(IllegalStateException("Credenciales incorrectas"))))
        vm.onEvent(LoginUiEvent.EmailChanged("ana@mail.com"))
        vm.onEvent(LoginUiEvent.PasswordChanged("secreta123"))
        vm.onEvent(LoginUiEvent.SignInClicked)

        assertNull(vm.state.value.signedInUserId)
        assertEquals("Credenciales incorrectas", vm.state.value.errorMessage)
        assertEquals(false, vm.state.value.isLoading)
    }
}
