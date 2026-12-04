package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.AuthRepository

class SignInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<String> {
        if (!email.contains("@")) return Result.failure(IllegalArgumentException("Correo inválido"))
        if (password.length < 6) return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres"))
        return repository.signIn(email.trim(), password)
    }
}
