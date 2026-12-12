package com.amalkphilip.scrollbane.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme

@Composable
fun AuthRoute(
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = ScrollbaneTheme.colors

    androidx.compose.runtime.LaunchedEffect(state.isAuthenticatedComplete) {
        if (state.isAuthenticatedComplete) {
            onAuthenticated()
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface)
                .navigationBarsPadding(),
    ) {
        GradientHeader {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
            ) {
                Text(
                    text = if (state.needsUsername) "Pick Your Handle" else "Sign In to Scrollbane",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sync streaks, XP, and weekly leagues across sessions.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScrollbaneCard {
                if (state.needsUsername) {
                    OutlinedTextField(
                        value = state.username,
                        onValueChange = viewModel::onUsernameChange,
                        label = { Text("Username") },
                        prefix = { Text("@") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryButton3D(
                        text = "Save Username",
                        enabled = !state.isBusy && state.username.trim().length >= 3,
                        onClick = { viewModel.saveUsername(onAuthenticated) },
                    )
                } else {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChange,
                        label = { Text("Email address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (state.otpSent) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text =
                                "Check your inbox — tap the sign-in link on this phone, " +
                                    "or enter the verification code if shown:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = state.otpCode,
                            onValueChange = viewModel::onOtpChange,
                            label = { Text("Verification code") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    state.errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.danger,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryButton3D(
                        text = if (state.otpSent) "Verify Code" else "Send Email Code",
                        enabled = !state.isBusy,
                        onClick = {
                            if (state.otpSent) viewModel.verifyOtp() else viewModel.sendOtp()
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { viewModel.continueOffline(onAuthenticated) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Continue Offline")
                    }
                }
            }
        }
    }
}
