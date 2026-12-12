package com.amalkphilip.scrollbane.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Composable
fun AuthRoute(
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isAuthenticatedComplete) {
        if (state.isAuthenticatedComplete) {
            onAuthenticated()
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFB3D9FF), Color(0xFF9AC5F2), Color(0xFF88B2DE)),
                    ),
                ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Defeat the Scroll &\nReclaim Your Focus",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF0B0B0F),
                textAlign = TextAlign.Center,
            )
        }

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(ScrollbaneTheme.colors.card)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp)
                    .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4B5563)),
            )
            Spacer(modifier = Modifier.height(22.dp))

            if (state.needsUsername) {
                UsernameStepContent(
                    state = state,
                    onUsernameChange = viewModel::onUsernameChange,
                    onSave = { viewModel.saveUsername(onAuthenticated) },
                )
            } else {
                AuthFormContent(
                    state = state,
                    viewModel = viewModel,
                    onAuthenticated = onAuthenticated,
                )
            }
        }
    }
}

@Composable
private fun AuthFormContent(
    state: AuthUiState,
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    val welcomePrefix =
        if (state.mode == AuthMode.SIGN_IN) "Welcome back to " else "Welcome to "

    Text(
        text =
            buildAnnotatedString {
                withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.Bold)) {
                    append(welcomePrefix)
                }
                withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.Bold)) {
                    append("Scrollbane")
                }
            },
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(26.dp))

    when (state.mode) {
        AuthMode.CREATE_ACCOUNT, AuthMode.SIGN_IN -> {
            PasswordAuthSection(state = state, viewModel = viewModel)
        }
        AuthMode.EMAIL_CODE -> {
            OtpAuthSection(state = state, viewModel = viewModel)
        }
    }

    state.errorMessage?.let { err ->
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = err,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.danger,
            textAlign = TextAlign.Center,
        )
    }

    Spacer(modifier = Modifier.height(14.dp))
    RowToggleLinks(
        mode = state.mode,
        onSelectMode = viewModel::setMode,
        onContinueOffline = { viewModel.continueOffline(onAuthenticated) },
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun PasswordAuthSection(
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    if (state.mode == AuthMode.CREATE_ACCOUNT) {
        UnderlineAuthField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            placeholder = "Your Name",
        )
        Spacer(modifier = Modifier.height(18.dp))
    }
    UnderlineAuthField(
        value = state.email,
        onValueChange = viewModel::onEmailChange,
        placeholder = "Your Email",
        keyboardType = KeyboardType.Email,
    )
    Spacer(modifier = Modifier.height(18.dp))
    UnderlineAuthField(
        value = state.password,
        onValueChange = viewModel::onPasswordChange,
        placeholder = if (state.mode == AuthMode.CREATE_ACCOUNT) "Create a Password" else "Password",
        keyboardType = KeyboardType.Password,
        isPassword = true,
        passwordVisible = state.passwordVisible,
        onTogglePassword = viewModel::togglePasswordVisibility,
    )
    Spacer(modifier = Modifier.height(26.dp))

    val ctaLabel = if (state.mode == AuthMode.CREATE_ACCOUNT) "Create Account" else "Sign In"
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(CircleShape)
                .background(if (state.isBusy) Color(0xFF4B5563) else Color(0xFF0B0B0F))
                .clickable(enabled = !state.isBusy, onClick = viewModel::submitPasswordAuth),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (state.isBusy) "Please wait..." else ctaLabel,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
    }
}

@Composable
private fun OtpAuthSection(
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    val colors = ScrollbaneTheme.colors
    UnderlineAuthField(
        value = state.email,
        onValueChange = viewModel::onEmailChange,
        placeholder = "Your Email",
        keyboardType = KeyboardType.Email,
    )
    if (state.otpSent) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Tap the sign-in link sent to your inbox, or enter the verification code:",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        UnderlineAuthField(
            value = state.otpCode,
            onValueChange = viewModel::onOtpChange,
            placeholder = "Verification Code",
            keyboardType = KeyboardType.Number,
        )
    }
    Spacer(modifier = Modifier.height(22.dp))
    PrimaryButton3D(
        text = if (state.otpSent) "Verify Code" else "Send Email Code",
        enabled = !state.isBusy,
        onClick = { if (state.otpSent) viewModel.verifyOtp() else viewModel.sendOtp() },
    )
}

@Composable
private fun RowToggleLinks(
    mode: AuthMode,
    onSelectMode: (AuthMode) -> Unit,
    onContinueOffline: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        TextButton(
            onClick = {
                val target =
                    if (mode == AuthMode.CREATE_ACCOUNT) AuthMode.SIGN_IN else AuthMode.CREATE_ACCOUNT
                onSelectMode(target)
            },
        ) {
            Text(
                text =
                    if (mode == AuthMode.CREATE_ACCOUNT) {
                        "Already have an account? Sign in"
                    } else {
                        "New here? Create an account"
                    },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
            )
        }
        if (mode != AuthMode.EMAIL_CODE) {
            TextButton(onClick = { onSelectMode(AuthMode.EMAIL_CODE) }) {
                Text(
                    text = "Sign in with email link / code instead",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }
        TextButton(onClick = onContinueOffline) {
            Text(
                text = "Continue Offline",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun UsernameStepContent(
    state: AuthUiState,
    onUsernameChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Text(
        text = "Choose Your Username",
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = colors.textPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Displayed on your weekly league leaderboard",
        style = MaterialTheme.typography.bodyMedium,
        color = colors.textSecondary,
    )
    Spacer(modifier = Modifier.height(24.dp))
    UnderlineAuthField(
        value = state.username,
        onValueChange = onUsernameChange,
        placeholder = "username (3–24 chars)",
    )
    state.errorMessage?.let { err ->
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = err, style = MaterialTheme.typography.bodyMedium, color = colors.danger)
    }
    Spacer(modifier = Modifier.height(24.dp))
    PrimaryButton3D(
        text = "Save Username",
        enabled = !state.isBusy && state.username.trim().length >= 3,
        onClick = onSave,
    )
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun UnderlineAuthField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
) {
    val colors = ScrollbaneTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle =
                    MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                    ),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation =
                    if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                cursorBrush = SolidColor(colors.primary),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isPassword) 42.dp else 8.dp)
                        .align(Alignment.Center),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textSecondary,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (isPassword && onTogglePassword != null) {
                IconButton(
                    onClick = onTogglePassword,
                    modifier = Modifier.align(Alignment.CenterEnd),
                ) {
                    Icon(
                        imageVector =
                            if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = colors.textSecondary,
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.border)
    }
}
