package com.amalkphilip.scrollbane.feature.onboarding

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amalkphilip.scrollbane.core.domain.model.AuthResult
import com.amalkphilip.scrollbane.core.domain.model.AuthState
import com.amalkphilip.scrollbane.core.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthMode {
    CREATE_ACCOUNT,
    SIGN_IN,
    EMAIL_CODE,
}

@Immutable
data class AuthUiState(
    val mode: AuthMode = AuthMode.CREATE_ACCOUNT,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val otpCode: String = "",
    val username: String = "",
    val otpSent: Boolean = false,
    val needsUsername: Boolean = false,
    val isAuthenticatedComplete: Boolean = false,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class AuthViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(AuthUiState())
        val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

        init {
            viewModelScope.launch {
                var sawSignedOut = false
                authRepository.authState.collect { authState ->
                    when (authState) {
                        is AuthState.SignedOut -> sawSignedOut = true
                        is AuthState.SignedIn -> {
                            val existingHandle = authState.user.username
                            if (existingHandle.isNullOrBlank()) {
                                _uiState.update {
                                    it.copy(
                                        email = authState.user.email ?: it.email,
                                        isBusy = false,
                                        needsUsername = true,
                                        errorMessage = null,
                                    )
                                }
                            } else if (sawSignedOut) {
                                _uiState.update {
                                    it.copy(
                                        isBusy = false,
                                        needsUsername = false,
                                        isAuthenticatedComplete = true,
                                        errorMessage = null,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        fun setMode(mode: AuthMode) {
            _uiState.update { it.copy(mode = mode, otpSent = false, errorMessage = null) }
        }

        fun onNameChange(value: String) {
            _uiState.update { it.copy(name = value, errorMessage = null) }
        }

        fun onEmailChange(value: String) {
            _uiState.update { it.copy(email = value, errorMessage = null) }
        }

        fun onPasswordChange(value: String) {
            _uiState.update { it.copy(password = value, errorMessage = null) }
        }

        fun togglePasswordVisibility() {
            _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
        }

        fun onOtpChange(value: String) {
            _uiState.update { it.copy(otpCode = value, errorMessage = null) }
        }

        fun onUsernameChange(value: String) {
            _uiState.update { it.copy(username = value, errorMessage = null) }
        }

        fun submitPasswordAuth() {
            viewModelScope.launch {
                val snap = _uiState.value
                _uiState.update { it.copy(isBusy = true, errorMessage = null) }
                val res =
                    if (snap.mode == AuthMode.CREATE_ACCOUNT) {
                        authRepository.signUpWithEmailPassword(snap.name, snap.email, snap.password)
                    } else {
                        authRepository.signInWithEmailPassword(snap.email, snap.password)
                    }
                when (res) {
                    is AuthResult.Success -> _uiState.update { it.copy(isBusy = false) }
                    is AuthResult.Error -> _uiState.update { it.copy(isBusy = false, errorMessage = res.message) }
                }
            }
        }

        fun sendOtp() {
            viewModelScope.launch {
                _uiState.update { it.copy(isBusy = true, errorMessage = null) }
                when (val res = authRepository.sendEmailOtp(_uiState.value.email)) {
                    is AuthResult.Success -> _uiState.update { it.copy(isBusy = false, otpSent = true) }
                    is AuthResult.Error -> _uiState.update { it.copy(isBusy = false, errorMessage = res.message) }
                }
            }
        }

        fun verifyOtp() {
            viewModelScope.launch {
                _uiState.update { it.copy(isBusy = true, errorMessage = null) }
                when (val res = authRepository.verifyEmailOtp(_uiState.value.email, _uiState.value.otpCode)) {
                    is AuthResult.Success -> _uiState.update { it.copy(isBusy = false) }
                    is AuthResult.Error -> _uiState.update { it.copy(isBusy = false, errorMessage = res.message) }
                }
            }
        }

        fun saveUsername(onDone: () -> Unit) {
            viewModelScope.launch {
                _uiState.update { it.copy(isBusy = true, errorMessage = null) }
                when (val res = authRepository.updateUsername(_uiState.value.username)) {
                    is AuthResult.Success -> {
                        _uiState.update { it.copy(isBusy = false) }
                        onDone()
                    }
                    is AuthResult.Error -> _uiState.update { it.copy(isBusy = false, errorMessage = res.message) }
                }
            }
        }

        fun continueOffline(onDone: () -> Unit) {
            viewModelScope.launch {
                _uiState.update { it.copy(isBusy = true, errorMessage = null) }
                val fallbackName =
                    _uiState.value.username
                        .ifBlank { _uiState.value.name }
                        .ifBlank { "amal" }
                when (val res = authRepository.signInOfflineDemo(fallbackName)) {
                    is AuthResult.Success -> {
                        _uiState.update { it.copy(isBusy = false) }
                        onDone()
                    }
                    is AuthResult.Error -> _uiState.update { it.copy(isBusy = false, errorMessage = res.message) }
                }
            }
        }
    }
