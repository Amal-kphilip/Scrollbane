package com.amalkphilip.scrollbane.core.domain.model

data class AuthUser(
    val id: String,
    val email: String?,
    val username: String?,
    val avatarColor: String = "#0A3DFF",
)

sealed interface AuthState {
    data object SignedOut : AuthState

    data class SignedIn(
        val user: AuthUser,
    ) : AuthState
}

sealed interface AuthResult {
    data object Success : AuthResult

    data class Error(
        val message: String,
    ) : AuthResult
}
