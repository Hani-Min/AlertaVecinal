package com.example.alertavecinal.domain.repository

// Paso 2) Contrato de autenticación
interface AuthRepository {
    fun currentUserId(): String?
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun signUp(email: String, password: String): Result<Unit>
    suspend fun signOut()
}