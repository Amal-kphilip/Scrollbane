package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.AuthResult
import com.amalkphilip.scrollbane.core.domain.model.AuthState
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<AuthState>

    suspend fun sendEmailOtp(email: String): AuthResult

    suspend fun verifyEmailOtp(
        email: String,
        code: String,
    ): AuthResult

    suspend fun signUpWithEmailPassword(
        name: String,
        email: String,
        password: String,
    ): AuthResult = AuthResult.Error("Email/password sign-up unsupported")

    suspend fun signInWithEmailPassword(
        email: String,
        password: String,
    ): AuthResult = AuthResult.Error("Email/password sign-in unsupported")

    suspend fun handleAuthRedirect(uriString: String): AuthResult = AuthResult.Error("Redirect handling unsupported")

    suspend fun signInOfflineDemo(username: String): AuthResult

    suspend fun updateUsername(username: String): AuthResult

    suspend fun signOut()

    suspend fun deleteAccount(): AuthResult
}
