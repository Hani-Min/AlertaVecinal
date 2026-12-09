package com.example.alertavecinal.data.remote

import com.example.alertavecinal.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

// Paso 4) Implementa el contrato de login del dominio con Supabase Auth
class AuthRepositoryImpl(private val client: SupabaseClient) : AuthRepository {

    override fun currentUserId(): String? {
        return client.auth.currentUserOrNull()?.id
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String): Result<Unit> {
        return try {
            client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        client.auth.signOut()
    }
}