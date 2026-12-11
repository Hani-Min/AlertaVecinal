package com.example.alertavecinal.fakes

import com.example.alertavecinal.domain.repository.AuthRepository

class FakeAuthRepository : AuthRepository {

    var currentUserIdValue: String? = null
    var shouldFailSignIn: Boolean = false
    var shouldFailSignUp: Boolean = false
    var signInException: Throwable = Exception("Invalid login credentials")
    var signUpException: Throwable = Exception("User already registered")

    var signInCallsCount: Int = 0
    var signUpCallsCount: Int = 0
    var signOutCallsCount: Int = 0

    var lastSignInEmail: String? = null
    var lastSignInPassword: String? = null

    override fun currentUserId(): String? {
        return currentUserIdValue
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        signInCallsCount++
        lastSignInEmail = email
        lastSignInPassword = password

        return if (shouldFailSignIn) {
            Result.failure(signInException)
        } else {
            currentUserIdValue = "user_123"
            Result.success(Unit)
        }
    }

    override suspend fun signUp(email: String, password: String): Result<Unit> {
        signUpCallsCount++
        return if (shouldFailSignUp) {
            Result.failure(signUpException)
        } else {
            currentUserIdValue = "user_123"
            Result.success(Unit)
        }
    }

    override suspend fun signOut() {
        signOutCallsCount++
        currentUserIdValue = null
    }
}
