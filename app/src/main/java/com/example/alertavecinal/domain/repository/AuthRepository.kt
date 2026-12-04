package com.example.alertavecinal.domain.repository

// Contrato de autenticación. La implementación concreta vive en data (Supabase Auth).
interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<String>
    suspend fun signUp(email: String, password: String): Result<String>
    suspend fun currentUserId(): String?
    suspend fun signOut(): Result<Unit>
}
