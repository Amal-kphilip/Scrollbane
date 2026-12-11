package com.amalkphilip.scrollbane.core.data.auth

import com.amalkphilip.scrollbane.core.data.remote.SupabaseApiClient
import com.amalkphilip.scrollbane.core.domain.model.AuthResult
import com.amalkphilip.scrollbane.core.domain.model.AuthState
import com.amalkphilip.scrollbane.core.domain.model.AuthUser
import com.amalkphilip.scrollbane.core.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseAuthRepository
    @Inject
    constructor(
        private val tokenStorage: TokenStorage,
        private val apiClient: SupabaseApiClient,
    ) : AuthRepository {
        private val _authState = MutableStateFlow(loadInitialState())
        override val authState: Flow<AuthState> = _authState.asStateFlow()

        private fun loadInitialState(): AuthState {
            val uid = tokenStorage.userId ?: return AuthState.SignedOut
            return AuthState.SignedIn(
                AuthUser(
                    id = uid,
                    email = tokenStorage.email,
                    username = tokenStorage.username,
                ),
            )
        }

        override suspend fun sendEmailOtp(email: String): AuthResult {
            val trimmed = email.trim()
            if (!trimmed.contains("@")) return AuthResult.Error("Enter a valid email address")
            if (!apiClient.isConfigured) {
                return AuthResult.Error("Supabase URL not configured in local build; use Offline Profile mode.")
            }
            val res =
                runCatching {
                    apiClient.postJson(
                        "/auth/v1/otp",
                        buildJsonObject {
                            put("email", trimmed)
                            put("create_user", true)
                        },
                    )
                }.getOrElse { return AuthResult.Error(it.message ?: "Network error") }

            return if (res.isSuccessful) {
                AuthResult.Success
            } else {
                AuthResult.Error("Failed to send code (${res.code})")
            }
        }

        override suspend fun verifyEmailOtp(
            email: String,
            code: String,
        ): AuthResult {
            if (!apiClient.isConfigured) {
                return AuthResult.Error("Supabase URL not configured")
            }
            val res =
                runCatching {
                    apiClient.postJson(
                        "/auth/v1/verify",
                        buildJsonObject {
                            put("email", email.trim())
                            put("token", code.trim())
                            put("type", "email")
                        },
                    )
                }.getOrElse { return AuthResult.Error(it.message ?: "Network error") }

            if (!res.isSuccessful) {
                return AuthResult.Error("Invalid or expired code")
            }

            val jsonObj = apiClient.json.parseToJsonElement(res.body).jsonObject
            val access = jsonObj["access_token"]?.jsonPrimitive?.content ?: return AuthResult.Error("Missing token")
            val refresh = jsonObj["refresh_token"]?.jsonPrimitive?.content
            val userObj = jsonObj["user"]?.jsonObject
            val uid = userObj?.get("id")?.jsonPrimitive?.content ?: UUID.randomUUID().toString()

            tokenStorage.accessToken = access
            tokenStorage.refreshToken = refresh
            tokenStorage.userId = uid
            tokenStorage.email = email.trim()
            _authState.value = loadInitialState()
            return AuthResult.Success
        }

        override suspend fun signInOfflineDemo(username: String): AuthResult {
            val clean = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
            if (clean.length < 3) return AuthResult.Error("Username must be at least 3 characters")
            tokenStorage.userId = tokenStorage.userId ?: UUID.randomUUID().toString()
            tokenStorage.username = clean
            _authState.value = loadInitialState()
            return AuthResult.Success
        }

        override suspend fun updateUsername(username: String): AuthResult {
            val clean = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
            if (clean.length < 3 || clean.length > 24) {
                return AuthResult.Error("Username must be 3–24 letters, numbers, or underscores")
            }
            val uid = tokenStorage.userId ?: return AuthResult.Error("Not signed in")
            val token = tokenStorage.accessToken
            if (apiClient.isConfigured && !token.isNullOrBlank()) {
                val res =
                    runCatching {
                        apiClient.postJson(
                            "/rest/v1/profiles",
                            buildJsonObject {
                                put("id", uid)
                                put("username", clean)
                            },
                            bearerToken = token,
                        )
                    }.getOrNull()
                if (res != null && !res.isSuccessful && res.code == 409) {
                    return AuthResult.Error("Username @$clean is already taken")
                }
            }
            tokenStorage.username = clean
            _authState.value = loadInitialState()
            return AuthResult.Success
        }

        override suspend fun signOut() {
            tokenStorage.clear()
            _authState.value = AuthState.SignedOut
        }

        override suspend fun deleteAccount(): AuthResult {
            val token = tokenStorage.accessToken
            if (apiClient.isConfigured && !token.isNullOrBlank()) {
                val res =
                    runCatching {
                        apiClient.postJson("/functions/v1/delete-account", buildJsonObject {}, bearerToken = token)
                    }.getOrElse { return AuthResult.Error(it.message ?: "Network error") }
                if (!res.isSuccessful) {
                    return AuthResult.Error("Delete failed (${res.code})")
                }
            }
            tokenStorage.clear()
            _authState.value = AuthState.SignedOut
            return AuthResult.Success
        }
    }
