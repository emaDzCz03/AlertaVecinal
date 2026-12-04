package com.example.alertavecinal.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.usecase.SignInUseCase
import com.example.alertavecinal.domain.usecase.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signIn: SignInUseCase,
    private val signUp: SignUpUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    init {
        // Si la sesión ya estaba guardada, entra directo
        viewModelScope.launch {
            val userId = authRepository.currentUserId()
            _state.update { it.copy(signedInUserId = userId) }
        }
    }

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.EmailChanged ->
                _state.update { it.copy(email = event.value, errorMessage = null) }

            is LoginUiEvent.PasswordChanged ->
                _state.update { it.copy(password = event.value, errorMessage = null) }

            LoginUiEvent.SignInClicked ->
                authenticate { signIn(_state.value.email, _state.value.password) }

            LoginUiEvent.SignUpClicked ->
                authenticate { signUp(_state.value.email, _state.value.password) }

            LoginUiEvent.SignOutClicked ->
                viewModelScope.launch {
                    authRepository.signOut()
                    _state.update { it.copy(signedInUserId = null, password = "") }
                }
        }
    }

    private fun authenticate(action: suspend () -> Result<String>) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            action()
                .onSuccess { userId ->
                    _state.update { it.copy(isLoading = false, signedInUserId = userId, password = "") }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Error desconocido")
                    }
                }
        }
    }
}
