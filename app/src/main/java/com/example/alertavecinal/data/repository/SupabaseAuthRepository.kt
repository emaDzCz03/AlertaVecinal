package com.example.alertavecinal.data.repository

import com.example.alertavecinal.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseAuthRepository @Inject constructor(
    private val supabase: SupabaseClient
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<String> = runCatching {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        supabase.auth.currentUserOrNull()?.id ?: error("No se pudo iniciar sesión")
    }

    override suspend fun signUp(email: String, password: String): Result<String> = runCatching {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        supabase.auth.currentUserOrNull()?.id
            ?: error("Cuenta creada. Desactiva 'Confirm email' en Supabase o confirma tu correo")
    }

    override suspend fun currentUserId(): String? = supabase.auth.currentUserOrNull()?.id

    override suspend fun signOut(): Result<Unit> = runCatching {
        supabase.auth.signOut()
    }
}
