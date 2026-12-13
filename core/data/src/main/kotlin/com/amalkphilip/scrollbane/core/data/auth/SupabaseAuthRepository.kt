package com.amalkphilip.scrollbane.core.data.auth

import android.net.Uri
import com.amalkphilip.scrollbane.core.data.remote.SupabaseApiClient
import com.amalkphilip.scrollbane.core.domain.model.AuthResult
import com.amalkphilip.scrollbane.core.domain.model.AuthState
import com.amalkphilip.scrollbane.core.domain.model.AuthUser
import com.amalkphilip.scrollbane.core.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.URLDecoder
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
                        "/auth/v1/otp?redirect_to=scrollbane%3A%2F%2Fauth-callback",
                        buildJsonObject {
                            put("email", trimmed)
                            put("create_user", true)
                        },
                    )
                }.getOrElse { return AuthResult.Error(it.message ?: "Network error") }

            return if (res.isSuccessful) {
                AuthResult.Success
            } else {
                val detail = extractAuthError(res.body)
                AuthResult.Error(detail ?: "Failed to send code (${res.code})")
            }
        }

        override suspend fun verifyEmailOtp(
            email: String,
            code: String,
        ): AuthResult {
            if (!apiClient.isConfigured) {
                return AuthResult.Error("Supabase URL not configured")
            }
            val cleanEmail = email.trim()
            val cleanCode = code.trim()
            if (cleanCode.isBlank()) {
                return AuthResult.Error("Enter the verification code from your email")
            }

            suspend fun tryVerify(otpType: String) =
                runCatching {
                    apiClient.postJson(
                        "/auth/v1/verify",
                        buildJsonObject {
                            put("email", cleanEmail)
                            put("token", cleanCode)
                            put("type", otpType)
                        },
                    )
                }

            val firstAttempt = tryVerify("email").getOrElse { return AuthResult.Error(it.message ?: "Network error") }
            val res =
                if (firstAttempt.isSuccessful) {
                    firstAttempt
                } else {
                    tryVerify("signup").getOrNull()?.takeIf { it.isSuccessful } ?: firstAttempt
                }

            if (!res.isSuccessful) {
                val detail = extractAuthError(res.body)
                return AuthResult.Error(detail ?: "Invalid or expired code")
            }

            val jsonObj = apiClient.json.parseToJsonElement(res.body).jsonObject
            return completeSessionFromJson(jsonObj, fallbackEmail = cleanEmail)
        }

        override suspend fun signUpWithEmailPassword(
            name: String,
            email: String,
            password: String,
        ): AuthResult {
            val cleanEmail = email.trim()
            if (!cleanEmail.contains("@")) return AuthResult.Error("Enter a valid email address")
            if (password.length < 6) return AuthResult.Error("Password must be at least 6 characters")
            if (!apiClient.isConfigured) {
                return AuthResult.Error("Supabase URL not configured in local build; use Offline Profile mode.")
            }

            val res =
                runCatching {
                    apiClient.postJson(
                        "/auth/v1/signup",
                        buildJsonObject {
                            put("email", cleanEmail)
                            put("password", password)
                        },
                    )
                }.getOrElse { return AuthResult.Error(it.message ?: "Network error") }

            if (!res.isSuccessful) {
                val detail = extractAuthError(res.body)
                return AuthResult.Error(detail ?: "Could not create account (${res.code})")
            }

            val jsonObj = apiClient.json.parseToJsonElement(res.body).jsonObject
            val hasDirectToken = jsonObj["access_token"]?.jsonPrimitive?.content != null
            val authRes =
                if (hasDirectToken) {
                    completeSessionFromJson(jsonObj, fallbackEmail = cleanEmail)
                } else {
                    signInWithEmailPassword(cleanEmail, password)
                }

            if (authRes is AuthResult.Success) {
                val baseHandle =
                    name
                        .trim()
                        .ifBlank { cleanEmail.substringBefore('@') }
                        .lowercase()
                        .replace(Regex("[^a-z0-9_]"), "")
                        .take(20)
                if (baseHandle.length >= 3) {
                    val tryPrimary = updateUsername(baseHandle)
                    if (tryPrimary is AuthResult.Error) {
                        val suffix = (100..999).random()
                        updateUsername("${baseHandle.take(16)}$suffix")
                    }
                }
            }
            return authRes
        }

        override suspend fun signInWithEmailPassword(
            email: String,
            password: String,
        ): AuthResult {
            val cleanEmail = email.trim()
            if (!cleanEmail.contains("@")) return AuthResult.Error("Enter a valid email address")
            if (password.isBlank()) return AuthResult.Error("Enter your password")
            if (!apiClient.isConfigured) {
                return AuthResult.Error("Supabase URL not configured in local build; use Offline Profile mode.")
            }

            val res =
                runCatching {
                    apiClient.postJson(
                        "/auth/v1/token?grant_type=password",
                        buildJsonObject {
                            put("email", cleanEmail)
                            put("password", password)
                        },
                    )
                }.getOrElse { return AuthResult.Error(it.message ?: "Network error") }

            if (!res.isSuccessful) {
                val detail = extractAuthError(res.body)
                return AuthResult.Error(detail ?: "Invalid email or password")
            }

            val jsonObj = apiClient.json.parseToJsonElement(res.body).jsonObject
            return completeSessionFromJson(jsonObj, fallbackEmail = cleanEmail)
        }

        override suspend fun handleAuthRedirect(uriString: String): AuthResult {
            if (!apiClient.isConfigured) return AuthResult.Error("Supabase URL not configured")
            val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return AuthResult.Error("Invalid auth link")

            val fragmentParams = parseKeyValuePairs(uri.encodedFragment)
            val errorDesc = uri.getQueryParameter("error_description") ?: fragmentParams["error_description"]
            if (!errorDesc.isNullOrBlank()) return AuthResult.Error(errorDesc)

            val accessToken = fragmentParams["access_token"] ?: uri.getQueryParameter("access_token")
            if (!accessToken.isNullOrBlank()) {
                val refreshToken = fragmentParams["refresh_token"] ?: uri.getQueryParameter("refresh_token")
                return completeSessionWithTokens(accessToken, refreshToken)
            }

            val tokenHash = uri.getQueryParameter("token_hash") ?: fragmentParams["token_hash"]
            if (!tokenHash.isNullOrBlank()) {
                val type = uri.getQueryParameter("type") ?: fragmentParams["type"] ?: "email"
                return verifyTokenHash(tokenHash, type)
            }

            return AuthResult.Error("Unrecognized sign-in redirect")
        }

        private suspend fun verifyTokenHash(
            tokenHash: String,
            type: String,
        ): AuthResult {
            val res =
                runCatching {
                    apiClient.postJson(
                        "/auth/v1/verify",
                        buildJsonObject {
                            put("token_hash", tokenHash)
                            put("type", type)
                        },
                    )
                }.getOrElse { return AuthResult.Error(it.message ?: "Network error") }

            if (!res.isSuccessful) {
                val detail = extractAuthError(res.body)
                return AuthResult.Error(detail ?: "Expired or invalid sign-in link")
            }
            val jsonObj = apiClient.json.parseToJsonElement(res.body).jsonObject
            return completeSessionFromJson(jsonObj, fallbackEmail = null)
        }

        private suspend fun completeSessionFromJson(
            jsonObj: JsonObject,
            fallbackEmail: String?,
        ): AuthResult {
            val access = jsonObj["access_token"]?.jsonPrimitive?.content ?: return AuthResult.Error("Missing token")
            val refresh = jsonObj["refresh_token"]?.jsonPrimitive?.content
            val userObj = jsonObj["user"]?.jsonObject
            val uid = userObj?.get("id")?.jsonPrimitive?.content ?: UUID.randomUUID().toString()
            val resolvedEmail = userObj?.get("email")?.jsonPrimitive?.content ?: fallbackEmail

            val existingUsername = fetchRemoteUsername(uid, access)
            tokenStorage.accessToken = access
            tokenStorage.refreshToken = refresh
            tokenStorage.userId = uid
            if (!resolvedEmail.isNullOrBlank()) tokenStorage.email = resolvedEmail
            tokenStorage.username = existingUsername
            _authState.value = loadInitialState()
            return AuthResult.Success
        }

        private suspend fun completeSessionWithTokens(
            accessToken: String,
            refreshToken: String?,
        ): AuthResult {
            val userRes =
                runCatching {
                    apiClient.get("/auth/v1/user", bearerToken = accessToken)
                }.getOrElse { return AuthResult.Error(it.message ?: "Failed to verify user session") }

            if (!userRes.isSuccessful) {
                return AuthResult.Error("Failed to verify session (${userRes.code})")
            }

            val userObj = apiClient.json.parseToJsonElement(userRes.body).jsonObject
            val uid = userObj["id"]?.jsonPrimitive?.content ?: return AuthResult.Error("Missing user ID")
            val email = userObj["email"]?.jsonPrimitive?.content
            val existingUsername = fetchRemoteUsername(uid, accessToken)

            tokenStorage.accessToken = accessToken
            tokenStorage.refreshToken = refreshToken
            tokenStorage.userId = uid
            if (!email.isNullOrBlank()) tokenStorage.email = email
            tokenStorage.username = existingUsername
            _authState.value = loadInitialState()
            return AuthResult.Success
        }

        private suspend fun fetchRemoteUsername(
            uid: String,
            accessToken: String,
        ): String? =
            runCatching {
                val res = apiClient.get("/rest/v1/profiles?id=eq.$uid&select=username", bearerToken = accessToken)
                if (!res.isSuccessful) return@runCatching null
                val arr = apiClient.json.parseToJsonElement(res.body).jsonArray
                arr
                    .firstOrNull()
                    ?.jsonObject
                    ?.get("username")
                    ?.jsonPrimitive
                    ?.content
            }.getOrNull()?.takeIf { it.isNotBlank() }

        private fun parseKeyValuePairs(encoded: String?): Map<String, String> {
            if (encoded.isNullOrBlank()) return emptyMap()
            return encoded
                .split("&")
                .mapNotNull { part ->
                    val idx = part.indexOf('=')
                    if (idx <= 0) {
                        null
                    } else {
                        val key = URLDecoder.decode(part.substring(0, idx), "UTF-8")
                        val value = URLDecoder.decode(part.substring(idx + 1), "UTF-8")
                        key to value
                    }
                }.toMap()
        }

        private fun extractAuthError(body: String): String? =
            runCatching {
                val obj = apiClient.json.parseToJsonElement(body).jsonObject
                obj["msg"]?.jsonPrimitive?.content
                    ?: obj["error_description"]?.jsonPrimitive?.content
                    ?: obj["message"]?.jsonPrimitive?.content
            }.getOrNull()?.takeIf { it.isNotBlank() }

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
                            "/rest/v1/profiles?on_conflict=id",
                            buildJsonObject {
                                put("id", uid)
                                put("username", clean)
                            },
                            bearerToken = token,
                            extraHeaders = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal"),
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
