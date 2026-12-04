package com.example.alertavecinal.presentation.auth

// Estado de la pantalla de acceso. La UI solo lo dibuja; no decide nada.
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val signedInUserId: String? = null
)

// Acciones que la UI puede pedir al ViewModel.
sealed interface LoginUiEvent {
    data class EmailChanged(val value: String) : LoginUiEvent
    data class PasswordChanged(val value: String) : LoginUiEvent
    data object SignInClicked : LoginUiEvent
    data object SignUpClicked : LoginUiEvent
    data object SignOutClicked : LoginUiEvent
}
