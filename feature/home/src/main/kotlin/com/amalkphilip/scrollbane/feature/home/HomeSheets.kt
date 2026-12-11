package com.amalkphilip.scrollbane.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneBottomSheet
import com.amalkphilip.scrollbane.core.designsystem.component.SegmentedToggle
import com.amalkphilip.scrollbane.core.designsystem.component.Stepper
import com.amalkphilip.scrollbane.core.designsystem.component.XpPill
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneRadii
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.gamification.XpCalculator
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockModeSheet(
    currentMode: BlockMode,
    blockedCount: Int,
    onSelectMode: (BlockMode) -> Unit,
    onOpenAppPicker: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Block Mode",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
            )
            SegmentedToggle(
                options = listOf("All Apps", "Specific Apps"),
                selectedIndex = if (currentMode == BlockMode.ALL_APPS) 0 else 1,
                onSelect = { idx ->
                    onSelectMode(if (idx == 0) BlockMode.ALL_APPS else BlockMode.SPECIFIC_APPS)
                },
            )
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                        .clickable(onClick = onOpenAppPicker)
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text =
                        if (currentMode == BlockMode.ALL_APPS) {
                            "Allowed Exceptions ($blockedCount)"
                        } else {
                            "Blocked Apps ($blockedCount)"
                        },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DurationSheet(
    initialMinutes: Int,
    initialBeastMode: Boolean,
    onConfirm: (Int, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var minutes by remember(initialMinutes) { mutableIntStateOf(initialMinutes) }
    var beastMode by remember(initialBeastMode) { mutableStateOf(initialBeastMode) }
    val previewXp = XpCalculator.calculateSessionXp(minutes, completed = true, beastMode = beastMode)

    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Duration",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
            )
            Stepper(
                valueText = formatDurationLabel(minutes),
                canDecrement = minutes > 15,
                canIncrement = minutes < 720,
                onDecrement = { minutes = (minutes - 15).coerceAtLeast(15) },
                onIncrement = { minutes = (minutes + 15).coerceAtMost(720) },
            )
            XpPill(xp = previewXp, prefix = "+")

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(colors.primary)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                    Text(
                        text = "Beast Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                }
                Switch(
                    checked = beastMode,
                    onCheckedChange = { beastMode = it },
                )
            }

            PrimaryButton3D(
                text = "Set Duration",
                onClick = { onConfirm(minutes, beastMode) },
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddIntentionSheet(
    installedApps: List<InstalledApp>,
    onSave: (String, String, Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var selectedApp by remember { mutableStateOf<InstalledApp?>(null) }
    var maxOpens by remember { mutableIntStateOf(10) }
    var minutesPerOpen by remember { mutableIntStateOf(5) }
    var showAppChooser by remember { mutableStateOf(false) }

    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "Set an App Intention",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text("I’ll open", style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
                Row(
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .background(colors.primaryContainer)
                            .clickable { showAppChooser = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedApp?.label ?: "Choose App",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primary,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.primary,
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text("no more than", style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
                Stepper(
                    valueText = maxOpens.toString(),
                    compact = true,
                    canDecrement = maxOpens > 1,
                    canIncrement = maxOpens < 50,
                    onDecrement = { maxOpens = (maxOpens - 1).coerceAtLeast(1) },
                    onIncrement = { maxOpens = (maxOpens + 1).coerceAtMost(50) },
                )
                Text("times a day", style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text("for", style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
                Stepper(
                    valueText = "$minutesPerOpen min",
                    compact = true,
                    canDecrement = minutesPerOpen > 1,
                    canIncrement = minutesPerOpen < 60,
                    onDecrement = { minutesPerOpen = (minutesPerOpen - 1).coerceAtLeast(1) },
                    onIncrement = { minutesPerOpen = (minutesPerOpen + 1).coerceAtMost(60) },
                )
                Text("each time", style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
            }

            PrimaryButton3D(
                text = "Set App Intention",
                enabled = selectedApp != null,
                onClick = {
                    val app = selectedApp ?: return@PrimaryButton3D
                    onSave(app.packageName, app.label, maxOpens, minutesPerOpen)
                },
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (showAppChooser) {
        AlertDialog(
            onDismissRequest = { showAppChooser = false },
            title = { Text("Choose App") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedApp = app
                                        showAppChooser = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppChooser = false }) { Text("Close") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndSessionFrictionSheet(
    onConfirmEnd: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var secondsLeft by remember { mutableIntStateOf(10) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
    }

    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "End Focus Session?",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
            )
            Text(
                text =
                    "Ending early forfeits all XP for this session. " +
                        "Wait $secondsLeft seconds if you still want to end.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
            PrimaryButton3D(
                text = if (secondsLeft > 0) "Wait (${secondsLeft}s)" else "End & Forfeit XP",
                enabled = secondsLeft == 0,
                containerColor = colors.danger,
                edgeColor = colors.danger.copy(alpha = 0.75f),
                onClick = onConfirmEnd,
            )
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Keep Focusing")
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    username: String,
    isSignedIn: Boolean,
    onOpenBackgroundSettings: () -> Unit,
    onGetHelp: () -> Unit,
    onUpdateUsername: (String) -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var showEditUsername by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var draftUsername by remember(username) { mutableStateOf(username) }

    ScrollbaneBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = username.removePrefix("@").take(1).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = if (username.startsWith("@")) username else "@$username",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { showEditUsername = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit username", modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = "Support",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textSecondary,
            )
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                        .background(colors.innerCard),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenBackgroundSettings)
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = colors.textPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Background Settings",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textSecondary)
                }
                HorizontalDivider(color = colors.border)
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onGetHelp)
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = colors.textPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Get Help", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textSecondary)
                }
            }

            ProfileAccountSection(
                isSignedIn = isSignedIn,
                onSignIn = onSignIn,
                onSignOut = onSignOut,
                onRequestDelete = { showDeleteConfirm = true },
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    ProfileDialogs(
        showEditUsername = showEditUsername,
        draftUsername = draftUsername,
        onDraftChange = { draftUsername = it },
        onConfirmEdit = {
            onUpdateUsername(draftUsername)
            showEditUsername = false
        },
        onDismissEdit = { showEditUsername = false },
        showDeleteConfirm = showDeleteConfirm,
        onConfirmDelete = {
            showDeleteConfirm = false
            onDeleteAccount()
        },
        onDismissDelete = { showDeleteConfirm = false },
    )
}

@Composable
private fun ProfileAccountSection(
    isSignedIn: Boolean,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Text(
        text = "Account",
        style = MaterialTheme.typography.titleMedium,
        color = colors.textSecondary,
    )
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(ScrollbaneRadii.InnerCard))
                .background(colors.innerCard),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = if (isSignedIn) onSignOut else onSignIn)
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isSignedIn) Icons.AutoMirrored.Rounded.Logout else Icons.Rounded.Login,
                contentDescription = null,
                tint = if (isSignedIn) colors.danger else colors.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isSignedIn) "Sign Out" else "Sign In / Sync Account",
                style = MaterialTheme.typography.titleMedium,
                color = if (isSignedIn) colors.danger else colors.primary,
            )
        }
        if (isSignedIn) {
            HorizontalDivider(color = colors.border)
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRequestDelete)
                        .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = colors.danger)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Delete Account", style = MaterialTheme.typography.titleMedium, color = colors.danger)
            }
        }
    }
}

@Composable
private fun ProfileDialogs(
    showEditUsername: Boolean,
    draftUsername: String,
    onDraftChange: (String) -> Unit,
    onConfirmEdit: () -> Unit,
    onDismissEdit: () -> Unit,
    showDeleteConfirm: Boolean,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    if (showEditUsername) {
        AlertDialog(
            onDismissRequest = onDismissEdit,
            title = { Text("Edit Username") },
            text = {
                OutlinedTextField(
                    value = draftUsername,
                    onValueChange = onDraftChange,
                    prefix = { Text("@") },
                    singleLine = true,
                )
            },
            confirmButton = { TextButton(onClick = onConfirmEdit) { Text("Save") } },
            dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel") } },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Delete Account?") },
            text = {
                Text("This permanently deletes your profile, XP, and league history from our servers.")
            },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) { Text("Delete Forever", color = colors.danger) }
            },
            dismissButton = { TextButton(onClick = onDismissDelete) { Text("Cancel") } },
        )
    }
}

internal fun formatDurationLabel(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}
