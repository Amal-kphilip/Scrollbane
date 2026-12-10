package com.amalkphilip.scrollbane.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.PermissionRow
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneBottomSheet
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.AppPermission
import com.amalkphilip.scrollbane.core.domain.model.PermissionsState

@Composable
fun PermissionsChecklistStep(
    permissions: PermissionsState,
    showAccessibilityDisclosure: Boolean,
    onPermissionClick: (AppPermission) -> Unit,
    onDismissDisclosure: () -> Unit,
    onConfirmDisclosure: () -> Unit,
    onContinueToAppPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ScrollbaneTheme.colors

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
                        .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                Text(
                    text = "Enable Protection",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Grant these permissions so Scrollbane can block apps reliably even when closed.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
        }

        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScrollbaneCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PermissionRow(
                        icon = Icons.Rounded.QueryStats,
                        title = "Usage Access",
                        subtitle = "Powers Screen Time & fallback app detection",
                        granted = permissions.usageAccess,
                        onClick = { onPermissionClick(AppPermission.USAGE_ACCESS) },
                    )
                    PermissionRow(
                        icon = Icons.Rounded.AccessibilityNew,
                        title = "Accessibility Service",
                        subtitle = "Instant detection of blocked apps & websites",
                        granted = permissions.accessibility,
                        onClick = { onPermissionClick(AppPermission.ACCESSIBILITY) },
                    )
                    PermissionRow(
                        icon = Icons.Rounded.Layers,
                        title = "Display over other apps",
                        subtitle = "Lets the block screen launch from background",
                        granted = permissions.overlay,
                        onClick = { onPermissionClick(AppPermission.OVERLAY) },
                    )
                    PermissionRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Notifications",
                        subtitle = "Shows active session timer & alerts",
                        granted = permissions.notifications,
                        onClick = { onPermissionClick(AppPermission.NOTIFICATIONS) },
                    )
                    PermissionRow(
                        icon = Icons.Rounded.Alarm,
                        title = "Exact Alarms",
                        subtitle = "Starts scheduled sessions on time",
                        granted = permissions.exactAlarms,
                        onClick = { onPermissionClick(AppPermission.EXACT_ALARMS) },
                    )
                    PermissionRow(
                        icon = Icons.Rounded.BatterySaver,
                        title = "Battery Optimization",
                        subtitle = "Prevents OS from killing the blocker",
                        granted = permissions.batteryOptimization,
                        onClick = { onPermissionClick(AppPermission.BATTERY_OPTIMIZATION) },
                    )
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimaryButton3D(
                text = if (permissions.coreBlockingReady) "Pick Apps to Block" else "Continue to App Picker",
                onClick = onContinueToAppPicker,
            )
            if (!permissions.allGranted) {
                TextButton(
                    onClick = onContinueToAppPicker,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "You can finish remaining permissions later in Profile",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }

    if (showAccessibilityDisclosure) {
        AccessibilityDisclosureSheet(
            onDismiss = onDismissDisclosure,
            onContinue = onConfirmDisclosure,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilityDisclosureSheet(
    onDismiss: () -> Unit,
    onContinue: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Accessibility Service Disclosure",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
            )
            Text(
                text =
                    "Scrollbane uses Android's Accessibility Service solely to detect which app is " +
                        "currently in the foreground so it can block apps you selected during active " +
                        "focus sessions, schedules, and App Intentions.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
            )
            Text(
                text =
                    "If you enable Website Blocking, Scrollbane reads only the browser address bar " +
                        "URL to block matching domains. Scrollbane never collects, stores, or transmits " +
                        "passwords, keystrokes, messages, or personal screen content.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            PrimaryButton3D(
                text = "Continue to Accessibility Settings",
                onClick = onContinue,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Not Now")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
